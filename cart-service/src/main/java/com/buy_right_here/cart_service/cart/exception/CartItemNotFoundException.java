package com.buy_right_here.cart_service.cart.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException(long productId) {
        super("Product " + productId + " is not in this cart");
    }
}
