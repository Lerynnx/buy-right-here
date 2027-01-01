package com.buy_right_here.inventory_service.messaging;

import com.buy_right_here.inventory_service.inventory.StockLabel;

public record LabelUpdatedEvent(
    String eventId,
    long productId,
    StockLabel stockLabel,
    long version,
    String traceId) {}
