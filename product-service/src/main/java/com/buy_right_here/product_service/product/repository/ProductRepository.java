package com.buy_right_here.product_service.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.buy_right_here.product_service.config.ApplicationConstants;

import com.buy_right_here.product_service.product.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>  {

    @Query(value = ApplicationConstants.PRODUCT_PAGINATION_QUERY, nativeQuery = true)
    List<Product> getProductsWithPagination(@Param("offset") int offset, @Param("limit") int limit);
    
    @Query(value = ApplicationConstants.PRODUCT_CATALOG_QUERY, nativeQuery = true)
    List<Product> getProductsForCatalog(
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("category") Long category,
            @Param("brand") Long brand,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("keywordsString") String keywordsString);
    
    @Query(value = ApplicationConstants.PRODUCT_CATALOG_COUNT_QUERY, nativeQuery = true)
    int getTotalCountForCatalog(
            @Param("category") Long category,
            @Param("brand") Long brand,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("keywordsString") String keywordsString);

    @Modifying
    @Query(value = """
            INSERT INTO inventory_label_versions (product_id, version)
            VALUES (:productId, :version)
            ON CONFLICT (product_id) DO UPDATE
            SET version = EXCLUDED.version
            WHERE inventory_label_versions.version < EXCLUDED.version
            """, nativeQuery = true)
    int advanceInventoryLabelVersion(
            @Param("productId") long productId,
            @Param("version") long version);

    @Modifying
    @Query(value = """
            UPDATE products SET stock_label = :stockLabel
            WHERE id = :productId
              AND EXISTS (
                  SELECT 1 FROM inventory_label_versions
                  WHERE product_id = :productId AND version = :version
              )
            """, nativeQuery = true)
    int updateStockLabelForVersion(
            @Param("productId") long productId,
            @Param("stockLabel") String stockLabel,
            @Param("version") long version);
            
}