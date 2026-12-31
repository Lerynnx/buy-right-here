package com.buy_right_here.cart_service.cart.exception;

public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(long productId) {
        super("Product " + productId + " does not exist or is inactive");
    }
}
