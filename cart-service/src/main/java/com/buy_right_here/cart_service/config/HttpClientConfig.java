package com.buy_right_here.cart_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

    @Bean
    RestClient productRestClient(
            RestClient.Builder builder,
            @Value("${app.product.base-url}") String productBaseUrl) {
        return builder.baseUrl(productBaseUrl).build();
    }
}
