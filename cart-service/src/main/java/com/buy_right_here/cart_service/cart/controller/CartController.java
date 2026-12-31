package com.buy_right_here.cart_service.cart.controller;

import com.buy_right_here.cart_service.cart.dto.AddCartItemRequest;
import com.buy_right_here.cart_service.cart.dto.CartResponse;
import com.buy_right_here.cart_service.cart.dto.UpdateCartItemRequest;
import com.buy_right_here.cart_service.cart.exception.InvalidCartIdentityException;
import com.buy_right_here.cart_service.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal Jwt jwt) {
        return cartService.getCart(userId(jwt), jwt.getTokenValue());
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddCartItemRequest request) {
        CartResponse cart = cartService.addItem(
                userId(jwt), jwt.getTokenValue(), request.productId(), request.quantity());
        return ResponseEntity.status(HttpStatus.OK).body(cart);
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItem(
                userId(jwt), jwt.getTokenValue(), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long productId) {
        return cartService.removeItem(userId(jwt), jwt.getTokenValue(), productId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal Jwt jwt) {
        cartService.clearCart(userId(jwt));
        return ResponseEntity.noContent().build();
    }

    private String userId(Jwt jwt) {
        String subject = jwt == null ? null : jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new InvalidCartIdentityException();
        }
        return subject;
    }
}
