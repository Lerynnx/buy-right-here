package com.buy_right_here.cart_service.cart.client;

import com.buy_right_here.cart_service.cart.dto.ProductSummary;
import com.buy_right_here.cart_service.cart.exception.ProductServiceUnavailableException;
import com.buy_right_here.cart_service.cart.exception.ProductUnavailableException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(RestClient productRestClient) {
        this.restClient = productRestClient;
    }

    public ProductSummary getProduct(long productId, String accessToken) {
        try {
            ProductSummary product = restClient.get()
                    .uri("/products/{id}", productId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(ProductSummary.class);
            if (product == null || !product.active()) {
                throw new ProductUnavailableException(productId);
            }
            return product;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ProductUnavailableException(productId);
            }
            throw new ProductServiceUnavailableException(exception);
        } catch (ResourceAccessException exception) {
            throw new ProductServiceUnavailableException(exception);
        }
    }
}
