package com.hackathon.diningai;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    private final PayPalService paypal;

    public PaymentController(PayPalService paypal) {
        this.paypal = paypal;
    }

    @GetMapping("/api/paypal-config")
    public Map<String, String> config() {
        return Map.of("clientId", paypal.getClientId());
    }

    @PostMapping("/api/orders")
    public ResponseEntity<Map<String, String>> createOrder(@RequestBody OrderRequest request) {
        try {
            if (request.items() == null || request.items().isEmpty()) {
                return error(400, "The order is empty.");
            }
            if (request.tipPercent() < 0 || request.tipPercent() > 100) {
                return error(400, "Invalid tip.");
            }

            BigDecimal subtotal = BigDecimal.ZERO;
            int count = 0;
            for (OrderRequest.Item item : request.items()) {
                if (item.quantity() < 1 || item.price() < 0) {
                    return error(400, "Invalid item in the order.");
                }
                subtotal = subtotal.add(BigDecimal.valueOf(item.price())
                        .multiply(BigDecimal.valueOf(item.quantity())));
                count += item.quantity();
            }

            BigDecimal tip = subtotal.multiply(BigDecimal.valueOf(request.tipPercent()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(tip).setScale(2, RoundingMode.HALF_UP);
            if (total.signum() <= 0) {
                return error(400, "The total must be greater than zero.");
            }

            String currency = request.currency() == null ? "USD" : request.currency().toUpperCase();
            String description = "Dining AI Assistant order: " + count + " item(s), "
                    + request.tipPercent() + "% tip";

            String orderId = paypal.createOrder(total.toPlainString(), currency, description);
            return ResponseEntity.ok(Map.of("orderId", orderId, "total", total.toPlainString()));
        } catch (Exception e) {
            return error(502, e.getMessage());
        }
    }

    @PostMapping("/api/orders/{orderId}/capture")
    public ResponseEntity<Object> capture(@PathVariable("orderId") String orderId) {
        try {
            return ResponseEntity.ok(paypal.captureOrder(orderId));
        } catch (Exception e) {
            return ResponseEntity.status(502).body(Map.of("error", String.valueOf(e.getMessage())));
        }
    }

    private ResponseEntity<Map<String, String>> error(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", String.valueOf(message)));
    }
}