package org.edusharing;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.util.Arrays;
import java.util.Base64;

public class Main {

    private static final String DOMAIN = "https://example.tld";
    private static final String AUTH_URL = DOMAIN + "/edu-sharing/rest/authentication/v1/validateSession";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "";

    public static void main(String[] args) throws Exception {
        String loginResponse, sessionResponse;
        String jsessionId = null;
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            // Step 1: Call with Basic Auth
            System.out.println("=== Step 1: Basic Auth Request ===");
            HttpGet loginRequest = new HttpGet(AUTH_URL);
            loginRequest.setHeader("Accept", "application/json");
            loginRequest.setHeader("Content-Type", "application/json");
            String auth = USERNAME + ":" + PASSWORD;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            loginRequest.setHeader("Authorization", "Basic " + encodedAuth);
            Header[] setCookie;
            try (CloseableHttpResponse response = httpClient.execute(loginRequest)) {
                System.out.println("Response Code: " + response.getCode());
                loginResponse = EntityUtils.toString(response.getEntity());
                // Normally, you would validate the JSON Response username using an api model here
                System.out.println(loginResponse);
                setCookie = response.getHeaders("Set-Cookie");
            }
            // Extract JSESSIONID manually from Set-Cookie
            if (setCookie != null) {
                Header cookieData = Arrays.stream(setCookie).filter(s -> s.getValue().contains("JSESSIONID")).findFirst().get();
                jsessionId = cookieData.getValue().split(";")[0]; // e.g., JSESSIONID=ABC123
                System.out.println("Extracted cookie: " + jsessionId);
            }
        }
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            // Step 2: Call again using stored cookie
            System.out.println("\n=== Step 2: Using JSESSIONID Cookie ===");
            HttpGet validateRequest = new HttpGet(AUTH_URL);
            validateRequest.setHeader("Cookie", jsessionId);
            try (CloseableHttpResponse response = httpClient.execute(validateRequest)) {
                System.out.println("Response Code: " + response.getCode());
                sessionResponse = EntityUtils.toString(response.getEntity());
                System.out.println(sessionResponse);

                System.out.println("Response is equal: " + sessionResponse.equals(loginResponse));
            }
        }
    }
}
