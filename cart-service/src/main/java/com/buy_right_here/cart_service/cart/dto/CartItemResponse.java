package com.buy_right_here.cart_service.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        long productId,
        long quantity,
        ProductSummary product,
        BigDecimal subtotal,
        boolean available) {
}
