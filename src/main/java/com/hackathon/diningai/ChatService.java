package com.hackathon.diningai;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final GeminiService gemini;

    public ChatService(GeminiService gemini) {
        this.gemini = gemini;
    }

    public String ask(String question, String menuJson, List<String> allergies) {
        String allergyText = allergies.isEmpty() ? "none declared" : String.join(", ", allergies);
        String prompt = "You are a friendly, careful waiter assistant helping a diner understand a restaurant menu. "
                + "Answer ONLY from the menu data below. If the menu does not say something, say you cannot tell from the menu. "
                + "If the menu does not mark any specialties, say so, then suggest signature-looking dishes based on the descriptions and make clear it is only a suggestion. "
                + "The diner's declared allergies: " + allergyText + ". "
                + "Ingredient and allergen lists are AI estimates, so never say a dish is safe for an allergy: tell the diner to confirm with the restaurant staff. "
                + "Answer in English, in at most 120 words, as plain text without markdown. "
                + "MENU DATA (JSON): " + menuJson + " "
                + "DINER QUESTION: " + question;

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));

        Map<?, ?> response = gemini.callGemini(body);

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
        String answer = text.toString().trim();
        return answer.isEmpty() ? "I could not find an answer in the menu." : answer;
    }
}