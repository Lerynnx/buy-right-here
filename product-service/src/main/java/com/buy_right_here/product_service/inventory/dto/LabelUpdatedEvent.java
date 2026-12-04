package com.buy_right_here.product_service.inventory.dto;

import com.buy_right_here.product_service.product.StockLabel;

public record LabelUpdatedEvent(
    long productId,
    StockLabel stockLabel,
    String traceId) {}