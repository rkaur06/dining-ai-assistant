package com.hackathon.diningai;

import java.util.List;

public record OrderRequest(List<Item> items, int tipPercent, String currency) {

    public record Item(String name, double price, int quantity) {
    }
}