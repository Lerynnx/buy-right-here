package com.buy_right_here.cart_service.cart.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        long totalQuantity,
        BigDecimal subtotal,
        Instant expiresAt) {
}
