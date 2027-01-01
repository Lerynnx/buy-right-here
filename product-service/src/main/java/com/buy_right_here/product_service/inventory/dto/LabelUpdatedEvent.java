package com.buy_right_here.product_service.inventory.dto;

import com.buy_right_here.product_service.product.StockLabel;

public record LabelUpdatedEvent(
    String eventId,
    long productId,
    StockLabel stockLabel,
    long version,
    String traceId) {}