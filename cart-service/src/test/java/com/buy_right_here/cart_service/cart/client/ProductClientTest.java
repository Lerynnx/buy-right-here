package com.buy_right_here.cart_service.cart.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.buy_right_here.cart_service.cart.exception.ProductUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ProductClientTest {

    @Test
    void fetchesCurrentProductUsingTheCallerToken() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://product-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://product-service/products/42"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer user-token"))
                .andRespond(withSuccess("""
                        {"id":42,"name":"Notebook","price":12.5,"stock":10,
                         "stockLabel":"IN_STOCK","active":true}
                        """, MediaType.APPLICATION_JSON));
        ProductClient productClient = new ProductClient(builder.build());

        var product = productClient.getProduct(42, "user-token");

        assertEquals("Notebook", product.name());
        assertEquals(12.5, product.price());
        server.verify();
    }

    @Test
    void rejectsProductsThatAreNoLongerActive() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://product-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://product-service/products/42"))
                .andRespond(withSuccess("""
                        {"id":42,"name":"Notebook","price":12.5,"active":false}
                        """, MediaType.APPLICATION_JSON));
        ProductClient productClient = new ProductClient(builder.build());

        assertThrows(ProductUnavailableException.class,
                () -> productClient.getProduct(42, "user-token"));
        server.verify();
    }
}
