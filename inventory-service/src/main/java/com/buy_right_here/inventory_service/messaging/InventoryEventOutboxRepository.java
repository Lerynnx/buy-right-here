package com.buy_right_here.inventory_service.messaging;

import org.springframework.data.r2dbc.repository.R2dbcRepository;

import reactor.core.publisher.Flux;

public interface InventoryEventOutboxRepository extends R2dbcRepository<InventoryEventOutbox, Long> {

    Flux<InventoryEventOutbox> findTop100ByOrderByIdAsc();
}
