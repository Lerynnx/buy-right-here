package com.buy_right_here.cart_service.cart.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.buy_right_here.cart_service.cart.dto.CartResponse;
import com.buy_right_here.cart_service.cart.service.CartService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class CartControllerTest {

    @Test
    void identifiesCartByAuthenticatedTokenSubject() {
        CartService cartService = mock(CartService.class);
        CartResponse expected = new CartResponse(List.of(), 0, BigDecimal.ZERO, null);
        Jwt jwt = Jwt.withTokenValue("access-token")
                .header("alg", "none")
                .subject("customer-123")
                .build();
        when(cartService.getCart("customer-123", "access-token")).thenReturn(expected);
        CartController controller = new CartController(cartService);

        assertEquals(expected, controller.getCart(jwt));
        verify(cartService).getCart("customer-123", "access-token");
    }
}
