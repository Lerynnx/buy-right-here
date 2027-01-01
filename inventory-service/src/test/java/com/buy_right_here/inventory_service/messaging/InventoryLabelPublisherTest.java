package com.buy_right_here.inventory_service.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.pulsar.core.PulsarTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.buy_right_here.inventory_service.inventory.StockLabel;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import reactor.core.publisher.Mono;

class InventoryLabelPublisherTest {

    @Test
    void storesLabelEventInOutboxWithoutPublishingDirectly() throws Exception {
        @SuppressWarnings("unchecked")
        PulsarTemplate<String> pulsarTemplate = mock(PulsarTemplate.class);
        InventoryEventOutboxRepository outboxRepository = mock(InventoryEventOutboxRepository.class);
        when(outboxRepository.save(any(InventoryEventOutbox.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        InventoryLabelPublisher publisher = new InventoryLabelPublisher(
                pulsarTemplate,
                new ObjectMapper(),
                "inventory-updated",
                new SimpleMeterRegistry(),
                outboxRepository);

        publisher.publish(21, StockLabel.LOW_STOCK, 8).block();

        var captor = org.mockito.ArgumentCaptor.forClass(InventoryEventOutbox.class);
        org.mockito.Mockito.verify(outboxRepository).save(captor.capture());
        LabelUpdatedEvent event = new ObjectMapper().readValue(
                captor.getValue().getPayload(), LabelUpdatedEvent.class);
        assertNotNull(event.eventId());
        assertEquals(21, event.productId());
        assertEquals(StockLabel.LOW_STOCK, event.stockLabel());
        assertEquals(8, event.version());
        verifyNoInteractions(pulsarTemplate);
    }
}
