package com.hackathon.diningai;

import java.util.List;
import java.util.Map;

public record ReceiptRequest(String email, String transactionId, String subtotal, String tip,
                             int tipPercent, String total, boolean bilingual,
                             Map<String, String> labels, List<Line> lines) {

    public record Line(String nameEnglish, String nameOriginal, int quantity, String amount) {
    }
}