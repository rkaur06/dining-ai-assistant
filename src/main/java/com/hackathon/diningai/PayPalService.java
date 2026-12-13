package com.hackathon.diningai;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class PayPalService {

    private static final String BASE = "https://api-m.sandbox.paypal.com";

    private final RestClient restClient = RestClient.create();
    private final String clientId;
    private final String clientSecret;

    public PayPalService(@Value("${paypal.client-id}") String clientId,
                         @Value("${paypal.client-secret}") String clientSecret) {
        this.clientId = clientId.trim();
        this.clientSecret = clientSecret.trim();
    }

    public String getClientId() {
        return clientId;
    }

    private String getAccessToken() {
        String credentials = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        Map<?, ?> response = restClient.post()
                .uri(BASE + "/v1/oauth2/token")
                .header("Authorization", "Basic " + credentials)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("grant_type=client_credentials")
                .retrieve()
                .body(Map.class);
        return (String) response.get("access_token");
    }

    public String createOrder(String total, String currency, String description) {
        Map<String, Object> body = Map.of(
                "intent", "CAPTURE",
                "purchase_units", List.of(Map.of(
                        "description", description,
                        "amount", Map.of("currency_code", currency, "value", total))));

        Map<?, ?> response = restClient.post()
                .uri(BASE + "/v2/checkout/orders")
                .header("Authorization", "Bearer " + getAccessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);
        return (String) response.get("id");
    }

    public Map<?, ?> captureOrder(String orderId) {
        return restClient.post()
                .uri(BASE + "/v2/checkout/orders/" + orderId + "/capture")
                .header("Authorization", "Bearer " + getAccessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of())
                .retrieve()
                .body(Map.class);
    }
}