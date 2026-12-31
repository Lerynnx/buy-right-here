package com.buy_right_here.cart_service.cart.controller;

import com.buy_right_here.cart_service.cart.exception.CartQuantityLimitException;
import com.buy_right_here.cart_service.cart.exception.CartItemNotFoundException;
import com.buy_right_here.cart_service.cart.exception.InvalidCartIdentityException;
import com.buy_right_here.cart_service.cart.exception.ProductServiceUnavailableException;
import com.buy_right_here.cart_service.cart.exception.ProductUnavailableException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CartExceptionHandler {

    @ExceptionHandler(InvalidCartIdentityException.class)
    ResponseEntity<Map<String, String>> handleInvalidIdentity(InvalidCartIdentityException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    ResponseEntity<Map<String, String>> handleCartItemNotFound(CartItemNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ProductUnavailableException.class)
    ResponseEntity<Map<String, String>> handleProductUnavailable(ProductUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(CartQuantityLimitException.class)
    ResponseEntity<Map<String, String>> handleQuantityLimit(CartQuantityLimitException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ProductServiceUnavailableException.class)
    ResponseEntity<Map<String, String>> handleProductServiceUnavailable(
            ProductServiceUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", exception.getMessage()));
    }
}
