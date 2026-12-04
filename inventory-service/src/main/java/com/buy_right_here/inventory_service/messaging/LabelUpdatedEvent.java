package com.buy_right_here.inventory_service.messaging;

import com.buy_right_here.inventory_service.inventory.StockLabel;

public record LabelUpdatedEvent(
    long productId,
    StockLabel stockLabel,
    String traceId) {}
