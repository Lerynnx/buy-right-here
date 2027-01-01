package com.buy_right_here.product_service.product.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.buy_right_here.product_service.inventory.dto.InventoryDTO;
import com.buy_right_here.product_service.messaging.InventorySyncOutbox;
import com.buy_right_here.product_service.messaging.InventorySyncOutboxRepository;
import com.buy_right_here.product_service.product.entity.Product;
import com.buy_right_here.product_service.product.repository.ProductRepository;

@Service
public class ProductInventorySyncService {

    private static final String BATCH_OPERATION = "BATCH";
    private static final String DELETE_OPERATION = "DELETE";

    private final ProductRepository productRepository;
    private final InventorySyncOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public ProductInventorySyncService(
            ProductRepository productRepository,
            InventorySyncOutboxRepository outboxRepository,
            ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<String> enqueueImportedBatches(
            String operationId,
            List<Product> products,
            List<Integer> stocks,
            int batchSize) {
        if (products.size() != stocks.size() || batchSize <= 0) {
            throw new IllegalArgumentException("Invalid product inventory batch");
        }

        List<String> idempotencyKeys = new ArrayList<>();
        for (int start = 0, batchNumber = 0; start < products.size();
                start += batchSize, batchNumber++) {
            String key = operationId + ":" + batchNumber;
            idempotencyKeys.add(key);
            if (outboxRepository.existsByIdempotencyKey(key)) {
                continue;
            }

            int end = Math.min(start + batchSize, products.size());
            List<Product> batchProducts = products.subList(start, end);
            batchProducts.forEach(this::preserveExistingStockLabel);
            List<Product> savedProducts = productRepository.saveAll(batchProducts);
            List<InventoryDTO> inventories = new ArrayList<>(savedProducts.size());
            for (int index = 0; index < savedProducts.size(); index++) {
                Product product = savedProducts.get(index);
                inventories.add(new InventoryDTO(0, product.getId(),
                        stocks.get(start + index), product.isActive()));
            }
            saveOutbox(key, BATCH_OPERATION, serialize(inventories));
        }
        return idempotencyKeys;
    }

    private void preserveExistingStockLabel(Product product) {
        if (product.getId() > 0) {
            productRepository.findById(product.getId())
                    .ifPresent(existing -> product.setStockLabel(existing.getStockLabel()));
        }
    }

    @Transactional
    public boolean deleteProductAndQueueInventory(Long productId) {
        if (!productRepository.existsById(productId)) {
            return false;
        }

        productRepository.deleteById(productId);
        saveOutbox(UUID.randomUUID().toString(), DELETE_OPERATION, productId.toString());
        return true;
    }

    private String serialize(List<InventoryDTO> inventories) {
        try {
            return objectMapper.writeValueAsString(inventories);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize inventory sync batch", exception);
        }
    }

    private void saveOutbox(String key, String operation, String payload) {
        InventorySyncOutbox outbox = new InventorySyncOutbox();
        outbox.setIdempotencyKey(key);
        outbox.setOperation(operation);
        outbox.setPayload(payload);
        outbox.setNextAttemptAt(java.time.Instant.now());
        outboxRepository.save(outbox);
    }
}
