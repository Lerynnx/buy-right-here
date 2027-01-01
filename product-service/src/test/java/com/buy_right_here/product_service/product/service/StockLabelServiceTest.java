package com.buy_right_here.product_service.product.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.buy_right_here.product_service.product.StockLabel;
import com.buy_right_here.product_service.inventory.dto.LabelUpdatedEvent;
import com.buy_right_here.product_service.messaging.ProcessedInventoryEvent;
import com.buy_right_here.product_service.messaging.ProcessedInventoryEventRepository;
import com.buy_right_here.product_service.product.repository.ProductRepository;

class StockLabelServiceTest {

    private ProductRepository productRepository;
    private ProcessedInventoryEventRepository eventRepository;
    private StockLabelService stockLabelService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        eventRepository = mock(ProcessedInventoryEventRepository.class);
        stockLabelService = new StockLabelService(productRepository, eventRepository);
    }

    @Test
    void persistsLabelReceivedFromInventoryUpdate() {
        when(eventRepository.existsById("event-2")).thenReturn(false);
        when(productRepository.advanceInventoryLabelVersion(1L, 2)).thenReturn(1);

        stockLabelService.updateLabel(
                new LabelUpdatedEvent("event-2", 1L, StockLabel.LOW_STOCK, 2, null));

        verify(productRepository).advanceInventoryLabelVersion(1L, 2);
        verify(productRepository).updateStockLabelForVersion(1L, "LOW_STOCK", 2);
        verify(eventRepository).save(org.mockito.ArgumentMatchers.any(ProcessedInventoryEvent.class));
    }

    @Test
    void ignoresDuplicateAndOlderInventoryEvents() {
        when(eventRepository.existsById("duplicate")).thenReturn(true);
        when(eventRepository.existsById("stale")).thenReturn(false);
        when(productRepository.advanceInventoryLabelVersion(1L, 2)).thenReturn(0);

        stockLabelService.updateLabel(
                new LabelUpdatedEvent("duplicate", 1L, StockLabel.SOLD_OUT, 4, null));
        stockLabelService.updateLabel(
                new LabelUpdatedEvent("stale", 1L, StockLabel.SOLD_OUT, 2, null));

        verify(productRepository).advanceInventoryLabelVersion(1L, 2);
        verify(productRepository, never()).updateStockLabelForVersion(
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong());
    }
}
