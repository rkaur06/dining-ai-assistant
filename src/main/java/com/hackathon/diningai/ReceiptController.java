package com.hackathon.diningai;

import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReceiptController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TRANSACTION = Pattern.compile("^[A-Za-z0-9]{6,30}$");
    private static final Map<String, String> ENGLISH = Map.of(
            "receipt", "Receipt",
            "subtotal", "Subtotal",
            "tip", "Tip",
            "total", "Total",
            "transactionId", "Transaction ID",
            "thankYou", "Thank you");

    private final EmailService emailService;

    public ReceiptController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/api/receipt")
    public ResponseEntity<Map<String, String>> send(@RequestBody ReceiptRequest r) {
        try {
            if (!emailService.isConfigured()) {
                return error(503, "Email sending is not configured on this server.");
            }
            if (r.email() == null || !EMAIL.matcher(r.email().trim()).matches()) {
                return error(400, "Please enter a valid email address.");
            }
            if (r.transactionId() == null || !TRANSACTION.matcher(r.transactionId()).matches()) {
                return error(400, "Invalid transaction.");
            }
            if (r.lines() == null || r.lines().isEmpty() || r.lines().size() > 50) {
                return error(400, "Invalid receipt.");
            }

            StringBuilder text = new StringBuilder();
            text.append(block(ENGLISH, false, r));
            String subject = "Your receipt - Dining AI Assistant";

            if (r.bilingual() && r.labels() != null) {
                text.append("\n----------------------------------------\n\n");
                text.append(block(r.labels(), true, r));
                subject = subject + " / " + label(r.labels(), "receipt", "Receipt");
            }

            emailService.send(r.email().trim(), subject, text.toString());
            return ResponseEntity.ok(Map.of("status", "sent"));
        } catch (Exception e) {
            return error(502, e.getMessage());
        }
    }

    private String block(Map<String, String> labels, boolean original, ReceiptRequest r) {
        StringBuilder sb = new StringBuilder();
        sb.append(label(labels, "receipt", "Receipt").toUpperCase()).append("\n");
        sb.append(label(labels, "transactionId", "Transaction ID")).append(": ")
                .append(clean(r.transactionId())).append("\n\n");

        for (ReceiptRequest.Line l : r.lines()) {
            String name = original ? l.nameOriginal() : l.nameEnglish();
            int qty = Math.max(1, Math.min(99, l.quantity()));
            sb.append(qty).append(" x ").append(clean(name)).append("  -  ")
                    .append(clean(l.amount())).append("\n");
        }

        sb.append("\n").append(label(labels, "subtotal", "Subtotal")).append(": ")
                .append(clean(r.subtotal())).append("\n");
        sb.append(label(labels, "tip", "Tip")).append(" (").append(r.tipPercent()).append("%): ")
                .append(clean(r.tip())).append("\n");
        sb.append(label(labels, "total", "Total")).append(": ")
                .append(clean(r.total())).append("\n\n");
        sb.append(label(labels, "thankYou", "Thank you")).append("!\n");
        return sb.toString();
    }

    private String label(Map<String, String> labels, String key, String fallback) {
        String value = labels == null ? null : labels.get(key);
        String cleaned = clean(value);
        return cleaned.isEmpty() ? fallback : cleaned;
    }

    private String clean(String s) {
        if (s == null) {
            return "";
        }
        String t = s.replaceAll("[\\p{Cntrl}]", " ").trim();
        return t.length() > 120 ? t.substring(0, 120) : t;
    }

    private ResponseEntity<Map<String, String>> error(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", String.valueOf(message)));
    }
}