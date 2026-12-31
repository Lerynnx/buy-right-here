package com.buy_right_here.cart_service.cart.exception;

public class CartQuantityLimitException extends RuntimeException {

    public CartQuantityLimitException(int maxQuantity) {
        super("Cart item quantity must be between 1 and " + maxQuantity);
    }
}
