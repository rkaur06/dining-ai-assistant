package com.hackathon.diningai;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AskController {

    public record AskRequest(String question, String menu, List<String> allergies) {
    }

    private final ChatService chat;

    public AskController(ChatService chat) {
        this.chat = chat;
    }

    @PostMapping("/api/ask")
    public ResponseEntity<Map<String, String>> ask(@RequestBody AskRequest r) {
        try {
            if (r.question() == null || r.question().isBlank() || r.question().length() > 500) {
                return error(400, "Please type a short question.");
            }
            if (r.menu() == null || r.menu().isBlank() || r.menu().length() > 40000) {
                return error(400, "Please read a menu first.");
            }
            List<String> allergies = r.allergies() == null ? List.of()
                    : r.allergies().stream()
                            .limit(20)
                            .map(a -> a == null ? "" : (a.length() > 40 ? a.substring(0, 40) : a))
                            .toList();
            String answer = chat.ask(r.question().trim(), r.menu(), allergies);
            return ResponseEntity.ok(Map.of("answer", answer));
        } catch (Exception e) {
            return error(502, e.getMessage());
        }
    }

    private ResponseEntity<Map<String, String>> error(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", String.valueOf(message)));
    }
}