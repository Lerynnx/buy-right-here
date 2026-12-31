package com.buy_right_here.cart_service.cart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.buy_right_here.cart_service.cart.client.ProductClient;
import com.buy_right_here.cart_service.cart.dto.ProductSummary;
import com.buy_right_here.cart_service.cart.exception.CartQuantityLimitException;
import com.buy_right_here.cart_service.config.CartProperties;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

class CartServiceTest {

    private StringRedisTemplate redisTemplate;
    private HashOperations<String, Object, Object> hashOperations;
    private ProductClient productClient;
    private CartService cartService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(StringRedisTemplate.class);
        hashOperations = mock(HashOperations.class);
        productClient = mock(ProductClient.class);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        cartService = new CartService(
                redisTemplate, productClient, new CartProperties(Duration.ofDays(30)));
    }

    @Test
    void returnsCurrentProductDetailsAndSubtotalForAuthenticatedSubject() {
        when(hashOperations.entries("cart:user:user-123"))
                .thenReturn(Map.of("42", "3"));
        when(productClient.getProduct(42, "user-token"))
                .thenReturn(new ProductSummary(42, "Notebook", 12.50, 20, "IN_STOCK", true));

        var cart = cartService.getCart("user-123", "user-token");

        assertEquals(3L, cart.totalQuantity());
        assertEquals("37.5", cart.subtotal().toPlainString());
        assertEquals("Notebook", cart.items().getFirst().product().name());
        verify(redisTemplate).expire(eq("cart:user:user-123"), eq(Duration.ofDays(30)));
    }

    @Test
    void addItemVerifiesProductAndExtendsCartTtl() {
        when(productClient.getProduct(42, "user-token"))
                .thenReturn(new ProductSummary(42, "Notebook", 12.50, 20, "IN_STOCK", true));
        when(redisTemplate.execute(
                org.mockito.ArgumentMatchers.<RedisScript<Long>>any(),
                eq(List.of("cart:user:user-123")),
                eq("42"),
                eq("2"),
                eq("2592000")))
                .thenReturn(2L);
        when(hashOperations.entries("cart:user:user-123")).thenReturn(Map.of("42", "2"));

        cartService.addItem("user-123", "user-token", 42, 2);

        verify(redisTemplate).execute(
                org.mockito.ArgumentMatchers.<RedisScript<Long>>any(),
                eq(List.of("cart:user:user-123")),
                eq("42"),
                eq("2"),
                eq("2592000"));
        verify(redisTemplate).expire("cart:user:user-123", Duration.ofDays(30));
    }

    @Test
    void rejectsQuantityAboveConfiguredLimitBeforeChangingRedis() {
        assertThrows(CartQuantityLimitException.class,
                () -> cartService.addItem("user-123", "user-token", 42, 100));

        verify(productClient, never()).getProduct(42, "user-token");
        verify(redisTemplate, never()).execute(
                org.mockito.ArgumentMatchers.<RedisScript<Long>>any(),
                org.mockito.ArgumentMatchers.<List<String>>any(),
                anyString(),
                anyString(),
                anyString());
    }

    @Test
    void updateReplacesQuantityAndRemoveDeletesTheItem() {
        when(hashOperations.hasKey("cart:user:user-123", "42")).thenReturn(true);
        when(productClient.getProduct(42, "user-token"))
                .thenReturn(new ProductSummary(42, "Notebook", 12.50, 20, "IN_STOCK", true));
        when(hashOperations.entries("cart:user:user-123"))
                .thenReturn(Map.of("42", "4"), Map.of());

        cartService.updateItem("user-123", "user-token", 42, 4);
        cartService.removeItem("user-123", "user-token", 42);

        verify(hashOperations).put("cart:user:user-123", "42", "4");
        verify(hashOperations).delete("cart:user:user-123", "42");
    }

    @Test
    void clearDeletesOnlyTheAuthenticatedUsersCartKey() {
        cartService.clearCart("user-123");

        verify(redisTemplate).delete("cart:user:user-123");
    }
}
