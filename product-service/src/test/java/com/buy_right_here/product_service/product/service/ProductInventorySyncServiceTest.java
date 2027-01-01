package com.buy_right_here.product_service.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.buy_right_here.product_service.inventory.dto.InventoryDTO;
import com.buy_right_here.product_service.messaging.InventorySyncOutbox;
import com.buy_right_here.product_service.messaging.InventorySyncOutboxRepository;
import com.buy_right_here.product_service.product.StockLabel;
import com.buy_right_here.product_service.product.entity.Product;
import com.buy_right_here.product_service.product.repository.ProductRepository;

class ProductInventorySyncServiceTest {

    private ProductRepository productRepository;
    private InventorySyncOutboxRepository outboxRepository;
    private ProductInventorySyncService syncService;

    @BeforeEach
    void setUp() {
        productRepository = org.mockito.Mockito.mock(ProductRepository.class);
        outboxRepository = org.mockito.Mockito.mock(InventorySyncOutboxRepository.class);
        syncService = new ProductInventorySyncService(
                productRepository, outboxRepository, new ObjectMapper());
    }

    @Test
    void persistsInventoryOutboxWithProductsInTheSameImportBatch() throws Exception {
        Product imported = new Product();
        imported.setId(15);
        imported.setActive(true);
        Product existing = new Product();
        existing.setStockLabel(StockLabel.LOW_STOCK);
        when(outboxRepository.existsByIdempotencyKey("import-1:0")).thenReturn(false);
        when(productRepository.findById(15L)).thenReturn(Optional.of(existing));
        when(productRepository.saveAll(List.of(imported))).thenReturn(List.of(imported));

        assertEquals(List.of("import-1:0"),
                syncService.enqueueImportedBatches("import-1", List.of(imported), List.of(7), 10));

        ArgumentCaptor<InventorySyncOutbox> captor = ArgumentCaptor.forClass(InventorySyncOutbox.class);
        verify(outboxRepository).save(captor.capture());
        List<InventoryDTO> payload = new ObjectMapper().readValue(
                captor.getValue().getPayload(), new TypeReference<>() {});
        assertEquals(List.of(new InventoryDTO(0, 15, 7, true)), payload);
        assertEquals(StockLabel.LOW_STOCK, imported.getStockLabel());
    }

    @Test
    void doesNotQueueAnAlreadyPendingImportBatchAgain() {
        when(outboxRepository.existsByIdempotencyKey("import-1:0")).thenReturn(true);

        assertEquals(List.of("import-1:0"),
                syncService.enqueueImportedBatches("import-1", List.of(new Product()), List.of(7), 10));

        verify(productRepository, never()).saveAll(any());
        verify(outboxRepository, never()).save(any(InventorySyncOutbox.class));
    }

    @Test
    void deletesProductAndPersistsInventoryDeleteCommandTogether() {
        when(productRepository.existsById(15L)).thenReturn(true);

        assertEquals(true, syncService.deleteProductAndQueueInventory(15L));

        verify(productRepository).deleteById(15L);
        ArgumentCaptor<InventorySyncOutbox> captor = ArgumentCaptor.forClass(InventorySyncOutbox.class);
        verify(outboxRepository).save(captor.capture());
        assertEquals("DELETE", captor.getValue().getOperation());
        assertEquals("15", captor.getValue().getPayload());
    }
}
