package com.hackathon.diningai;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmailService {

    private final RestClient restClient = RestClient.create();
    private final String apiKey;
    private final String from;

    public EmailService(@Value("${resend.api-key}") String apiKey,
                        @Value("${resend.from}") String from) {
        this.apiKey = apiKey.trim();
        this.from = from;
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    public void send(String to, String subject, String text) {
        Map<String, Object> body = Map.of(
                "from", from,
                "to", List.of(to),
                "subject", subject,
                "text", text);

        restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + apiKey)
                .header("User-Agent", "dining-ai-assistant")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}