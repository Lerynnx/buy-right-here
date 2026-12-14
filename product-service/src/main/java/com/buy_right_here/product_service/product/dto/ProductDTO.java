package com.buy_right_here.product_service.product.dto;

import com.buy_right_here.product_service.product.StockLabel;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductDTO (
    long id,
    long categoryId,
    Long brandId,
    String name,
    String description,
    double price,
    double tax, //IVA percentage (e.g., 0.21 for 21% tax)
    Integer stock,
    StockLabel stockLabel,
    Instant uploadingDate,
    List<String> imageUrls,
    Map<String, String> attributes,
    double rating,
    int totalReviews,
    boolean active
) {}