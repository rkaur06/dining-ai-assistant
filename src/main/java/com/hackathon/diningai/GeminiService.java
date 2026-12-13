package com.hackathon.diningai;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class GeminiService {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiService(@Value("${gemini.api-key}") String apiKey,
                         @Value("${gemini.model}") String model) {
        this.restClient = RestClient.create();
        this.apiKey = apiKey.trim();
        this.model = model;
    }

    public String analyzeMenu(byte[] imageBytes, String mimeType, String language) {
    	String prompt = "You are a restaurant menu assistant. Read this photo of a restaurant menu. "
                + "Return ONLY valid JSON in exactly this shape: "
                + "{\"restaurant\": string or null, \"originalLanguage\": string, \"currency\": ISO code like EUR or null, "
                + "\"receiptLabels\": {\"receipt\": string, \"subtotal\": string, \"tip\": string, \"total\": string, \"transactionId\": string, \"thankYou\": string}, "
                + "\"items\": [{\"originalName\": string, \"translatedName\": string, \"translatedDescription\": string, "
                + "\"category\": string, \"price\": number or null, \"likelyIngredients\": [string], \"possibleAllergens\": [string]}]}. "
                + "receiptLabels must contain the words Receipt, Subtotal, Tip, Total, Transaction ID and Thank you translated into the ORIGINAL language of the menu (not into " + language + "). "
                + "Translate names and descriptions into " + language + ". "
                + "Also translate the category names (like starters or desserts) into " + language + ". "
                + "If a price is missing use null. Do not invent dishes that are not on the menu.";

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(
                        Map.of("text", prompt),
                        Map.of("inline_data", Map.of(
                                "mime_type", mimeType,
                                "data", Base64.getEncoder().encodeToString(imageBytes)))))),
                "generationConfig", Map.of("responseMimeType", "application/json"));

        Map<?, ?> response = callGemini(body);

        List<?> candidates = (List<?>) response.get("candidates");
        Map<?, ?> first = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) first.get("content");
        List<?> parts = (List<?>) content.get("parts");

        StringBuilder text = new StringBuilder();
        for (Object part : parts) {
            Object t = ((Map<?, ?>) part).get("text");
            if (t != null) {
                text.append(t);
            }
        }
        return text.toString();
    }
    Map<?, ?> callGemini(Map<String, Object> body) {
        List<String> models = List.of(model, "gemini-flash-latest", "gemini-flash-lite-latest");
        RestClientResponseException lastError = null;

        for (String candidate : models) {
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    return restClient.post()
                            .uri("https://generativelanguage.googleapis.com/v1beta/models/" + candidate + ":generateContent")
                            .header("x-goog-api-key", apiKey)
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(body)
                            .retrieve()
                            .body(Map.class);
                } catch (RestClientResponseException e) {
                    lastError = e;
                    int status = e.getStatusCode().value();
                    if (status == 404) {
                        break;
                    }
                    if (status != 503 && status != 429) {
                        throw e;
                    }
                    if (attempt < 2) {
                        pause(2000);
                    }
                }
            }
        }
        throw lastError;
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}

   