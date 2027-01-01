package com.buy_right_here.product_service.product.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buy_right_here.product_service.inventory.dto.LabelUpdatedEvent;
import com.buy_right_here.product_service.messaging.ProcessedInventoryEvent;
import com.buy_right_here.product_service.messaging.ProcessedInventoryEventRepository;
import com.buy_right_here.product_service.product.repository.ProductRepository;

import java.time.Instant;

@Service
public class StockLabelService {

    private final ProductRepository productRepository;
    private final ProcessedInventoryEventRepository eventRepository;

    public StockLabelService(
            ProductRepository productRepository,
            ProcessedInventoryEventRepository eventRepository) {
        this.productRepository = productRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public void updateLabel(LabelUpdatedEvent event) {
        if (event.eventId() == null || event.version() <= 0
                || eventRepository.existsById(event.eventId())) {
            return;
        }

        if (productRepository.advanceInventoryLabelVersion(event.productId(), event.version()) > 0) {
            productRepository.updateStockLabelForVersion(
                    event.productId(), event.stockLabel().name(), event.version());
        }
        eventRepository.save(new ProcessedInventoryEvent(event.eventId(), Instant.now()));
    }
}
