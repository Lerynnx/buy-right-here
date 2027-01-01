package com.buy_right_here.product_service.messaging;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.buy_right_here.product_service.config.ApplicationConstants;
import com.buy_right_here.product_service.inventory.client.InventoryApiClient;
import com.buy_right_here.product_service.inventory.dto.InventoryDTO;

@Component
public class InventorySyncOutboxDispatcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(InventorySyncOutboxDispatcher.class);
    private static final String BATCH_OPERATION = "BATCH";
    private static final String DELETE_OPERATION = "DELETE";

    private final InventorySyncOutboxRepository outboxRepository;
    private final InventoryApiClient inventoryApiClient;
    private final ObjectMapper objectMapper;

    public InventorySyncOutboxDispatcher(
            InventorySyncOutboxRepository outboxRepository,
            InventoryApiClient inventoryApiClient,
            ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.inventoryApiClient = inventoryApiClient;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${app.inventory.sync.retry-interval:1000}")
    public void dispatchPending() {
        List<InventorySyncOutbox> due = outboxRepository
                .findTop100ByNextAttemptAtLessThanEqualOrderByIdAsc(Instant.now());
        due.forEach(this::dispatchAndRetryOnFailure);
    }

    public void dispatchByIdempotencyKey(String idempotencyKey) {
        outboxRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(outbox -> {
                    if (!dispatchAndRetryOnFailure(outbox)) {
                        throw new IllegalStateException("Inventory sync remains queued for retry");
                    }
                });
    }

    private boolean dispatchAndRetryOnFailure(InventorySyncOutbox outbox) {
        try {
            dispatch(outbox);
        } catch (RuntimeException exception) {
            outbox.setAttempts(outbox.getAttempts() + 1);
            long retrySeconds = Math.min(3600L, 1L << Math.min(outbox.getAttempts(), 12));
            outbox.setNextAttemptAt(Instant.now().plusSeconds(retrySeconds));
            outbox.setLastError(exception.getClass().getSimpleName());
            outboxRepository.save(outbox);
            LOGGER.warn("Inventory sync {} failed; retry scheduled in {} seconds",
                    outbox.getIdempotencyKey(), retrySeconds);
            return false;
        }

        outboxRepository.delete(outbox);
        LOGGER.info("Inventory sync {} completed", outbox.getIdempotencyKey());
        return true;
    }

    private void dispatch(InventorySyncOutbox outbox) {
        switch (outbox.getOperation()) {
            case BATCH_OPERATION -> inventoryApiClient.createOrUpdateInventories(
                    readBatch(outbox.getPayload()),
                    ApplicationConstants.INVENTORY_BATCH_PATH);
            case DELETE_OPERATION -> inventoryApiClient.deleteInventory(
                    Long.parseLong(outbox.getPayload()));
            default -> throw new IllegalArgumentException(
                    "Unsupported inventory sync operation: " + outbox.getOperation());
        }
    }

    private List<InventoryDTO> readBatch(String payload) {
        try {
            return objectMapper.readValue(payload, new TypeReference<>() {});
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            throw new IllegalStateException("Unable to deserialize inventory sync batch", exception);
        }
    }
}
