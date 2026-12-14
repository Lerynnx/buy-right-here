package com.buy_right_here.api_gateway.model;

public record BrandDTO(
        long id,
        String name,
        String description,
        boolean active
) {}
