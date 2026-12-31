package com.buy_right_here.cart_service.cart.dto;

public record ProductSummary(
        long id,
        String name,
        double price,
        Integer stock,
        String stockLabel,
        boolean active) {
}
