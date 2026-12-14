package com.buy_right_here.product_service.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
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
            @Param("brand") String brand,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("keywordsString") String keywordsString);
    
    @Query(value = ApplicationConstants.PRODUCT_CATALOG_COUNT_QUERY, nativeQuery = true)
    int getTotalCountForCatalog(
            @Param("category") Long category,
            @Param("brand") String brand,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("keywordsString") String keywordsString);
            
}