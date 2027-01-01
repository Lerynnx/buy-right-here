package com.buy_right_here.inventory_service.messaging;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.buy_right_here.inventory_service.config.ApplicationConstants;
import com.buy_right_here.inventory_service.inventory.StockLabel;

import io.micrometer.core.instrument.MeterRegistry;
import reactor.core.publisher.Mono;

@Component
public class InventoryLabelPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryLabelPublisher.class);

    private final PulsarTemplate<String> pulsarTemplate;
    private final ObjectMapper objectMapper;
    private final String inventoryUpdateTopic;
    private final MeterRegistry meterRegistry;
    private final InventoryEventOutboxRepository outboxRepository;

    public InventoryLabelPublisher(
            PulsarTemplate<String> pulsarTemplate,
            ObjectMapper objectMapper,
            @Value("${app.pulsar.inventory-update-topic}") String inventoryUpdateTopic,
            MeterRegistry meterRegistry,
            InventoryEventOutboxRepository outboxRepository) {
        this.pulsarTemplate = pulsarTemplate;
        this.objectMapper = objectMapper;
        this.inventoryUpdateTopic = inventoryUpdateTopic;
        this.meterRegistry = meterRegistry;
        this.outboxRepository = outboxRepository;
    }

    public Mono<Void> publish(long productId, StockLabel stockLabel, long version) {
        LabelUpdatedEvent event = new LabelUpdatedEvent(
                UUID.randomUUID().toString(),
                productId,
                stockLabel,
                version,
                MDC.get(ApplicationConstants.TRACE_ID_MDC_KEY));
        final String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            meterRegistry.counter(ApplicationConstants.INVENTORY_EVENTS_METRIC,
                    ApplicationConstants.EVENT_TAG, ApplicationConstants.EVENT_INVENTORY_UPDATED,
                    ApplicationConstants.RESULT_TAG, ApplicationConstants.FAILURE_RESULT).increment();
            LOGGER.error("Unable to serialize inventory update for product {}", productId, exception);
            return Mono.error(exception);
        }

        return outboxRepository.save(new InventoryEventOutbox(null, event.eventId(), payload)).then();
    }

    @Scheduled(fixedDelayString = "${app.pulsar.outbox-dispatch-interval:1000}")
    public void dispatchPendingEvents() {
        outboxRepository.findTop100ByOrderByIdAsc()
                .concatMap(this::sendAndRemove)
                .then()
                .block();
    }

    private Mono<Void> sendAndRemove(InventoryEventOutbox outboxEvent) {
        return Mono.fromFuture(pulsarTemplate.sendAsync(inventoryUpdateTopic, outboxEvent.getPayload()))
                .then(outboxRepository.delete(outboxEvent))
                .doOnSuccess(ignored -> {
                    meterRegistry.counter(ApplicationConstants.INVENTORY_EVENTS_METRIC,
                            ApplicationConstants.EVENT_TAG, ApplicationConstants.EVENT_INVENTORY_UPDATED,
                            ApplicationConstants.RESULT_TAG, ApplicationConstants.SUCCESS_RESULT).increment();
                    LOGGER.info("Published inventory event {} to {}",
                            outboxEvent.getEventId(), inventoryUpdateTopic);
                })
                .doOnError(exception -> {
                    meterRegistry.counter(ApplicationConstants.INVENTORY_EVENTS_METRIC,
                            ApplicationConstants.EVENT_TAG, ApplicationConstants.EVENT_INVENTORY_UPDATED,
                            ApplicationConstants.RESULT_TAG, ApplicationConstants.FAILURE_RESULT).increment();
                    LOGGER.error("Failed to publish inventory event {} to {}",
                            outboxEvent.getEventId(), inventoryUpdateTopic, exception);
                })
                .onErrorResume(exception -> Mono.empty());
    }
}
