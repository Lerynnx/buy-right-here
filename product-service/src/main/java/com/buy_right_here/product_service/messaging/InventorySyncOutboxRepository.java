package com.buy_right_here.product_service.messaging;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InventorySyncOutboxRepository extends JpaRepository<InventorySyncOutbox, Long> {

    Optional<InventorySyncOutbox> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<InventorySyncOutbox> findTop100ByNextAttemptAtLessThanEqualOrderByIdAsc(Instant now);
}
