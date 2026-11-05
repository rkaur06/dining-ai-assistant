package com.hackathon.diningai;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MenuController {

    private final GeminiService gemini;

    public MenuController(GeminiService gemini) {
        this.gemini = gemini;
    }

    @PostMapping(value = "/api/analyze-menu", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestParam("photo") MultipartFile photo,
                                          @RequestParam(value = "language", defaultValue = "English") String language) {
        try {
            String mime = photo.getContentType() != null ? photo.getContentType() : "image/jpeg";
            String json = gemini.analyzeMenu(photo.getBytes(), mime, language);
            return ResponseEntity.ok(json);
        } catch (Exception e) {
            String msg = String.valueOf(e.getMessage())
                    .replace("\\", "/").replace("\"", "'").replace("\n", " ").replace("\r", " ");
            return ResponseEntity.status(502).body("{\"error\":\"" + msg + "\"}");
        }
    }
}
