package com.buy_right_here.cart_service.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cart")
public record CartProperties(Duration ttl) {

    public CartProperties {
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("Cart TTL must be positive");
        }
    }
}
