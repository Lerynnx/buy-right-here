package com.buy_right_here.product_service.product.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.micrometer.core.instrument.MeterRegistry;

import com.buy_right_here.product_service.inventory.client.InventoryApiClient;
import com.buy_right_here.product_service.product.dto.ProductDTO;
import com.buy_right_here.product_service.inventory.dto.InventoryDTO;
import com.buy_right_here.product_service.product.entity.Product;
import com.buy_right_here.product_service.product.mapper.ProductMapper;
import com.buy_right_here.product_service.product.repository.ProductRepository;
import com.buy_right_here.product_service.config.ApplicationConstants;

@Service
public class ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final InventoryApiClient inventoryApiClient;
    private final ProductInventorySyncService inventorySyncService;
    private final ProductMapper productMapper;
    private final MeterRegistry meterRegistry;

    public ProductService(
            ProductRepository productRepository,
            InventoryApiClient inventoryApiClient,
            ProductInventorySyncService inventorySyncService,
            ProductMapper productMapper,
            MeterRegistry meterRegistry) {
        this.productRepository = productRepository;
        this.inventoryApiClient = inventoryApiClient;
        this.inventorySyncService = inventorySyncService;
        this.productMapper = productMapper;
        this.meterRegistry = meterRegistry;
    }

    public List<ProductDTO> getProducts(int offset, int limit) {
        List<ProductDTO> products = productRepository.getProductsWithPagination(offset, limit).stream()
                .map(productMapper::toDto)
                .toList();
        recordOperation("list", true);
        LOGGER.debug("Listed {} products with offset {} and limit {}", products.size(), offset, limit);
        return products;
    }

    public int getTotalCount() {
        return (int) productRepository.count();
    }

    public List<ProductDTO> getProductsForCatalog(int offset, int limit, Long category, Long brand, Double minPrice, Double maxPrice, String keywordsString) {
        List<ProductDTO> products = productRepository.getProductsForCatalog(offset, limit, category, brand, minPrice, maxPrice, keywordsString).stream()
                .map(productMapper::toDto)
                .toList();
        recordOperation("list_for_catalog", true);
        LOGGER.debug("Listed {} products for catalog with offset {}, limit {}, category {}, brand {}, minPrice {}, maxPrice {}, keywords {}", products.size(), offset, limit, category, brand, minPrice, maxPrice, keywordsString);
        return products;
    }


    public int getTotalCountForCatalog(Long category, Long brand, Double minPrice, Double maxPrice, String keywordsString) {
        int totalCount = productRepository.getTotalCountForCatalog(category, brand, minPrice, maxPrice, keywordsString);
        LOGGER.debug("Total count for catalog with category {}, brand {}, minPrice {}, maxPrice {}, keywords {} is {}", category, brand, minPrice, maxPrice, keywordsString, totalCount);
        return totalCount;
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            InventoryDTO inventory = inventoryApiClient.getInventoryByProductId(id);
            recordOperation("get", true);
            return productMapper.toDto(product, inventory);
        }
        recordOperation("get", false);
        LOGGER.debug("Product {} was not found", id);
        return null;
    }

    public String createOrUpdateProduct(Product product) {
        if (product.getId() > 0) {
            productRepository.findById(product.getId())
                    .ifPresent(existing -> product.setStockLabel(existing.getStockLabel()));
        }
        Product saved = productRepository.save(product);
        recordOperation("create_or_update", true);
        LOGGER.info("Product {} was created or updated", saved.getId());
        return Long.toString(saved.getId());
    }

    public boolean deleteProduct(Long id) {
        if (!inventorySyncService.deleteProductAndQueueInventory(id)) {
            recordOperation("delete", false);
            LOGGER.debug("Product {} was not found for deletion", id);
            return false;
        }
        recordOperation("delete", true);
        LOGGER.info("Product {} was deleted and its inventory cleanup was queued", id);
        return true;
    }

    private void recordOperation(String operation, boolean success) {
        meterRegistry.counter(ApplicationConstants.PRODUCT_OPERATIONS_METRIC,
                ApplicationConstants.METRIC_OPERATION_TAG, operation,
                ApplicationConstants.RESULT_TAG,
                success ? ApplicationConstants.SUCCESS_RESULT : ApplicationConstants.FAILURE_RESULT)
                .increment();
    }

}