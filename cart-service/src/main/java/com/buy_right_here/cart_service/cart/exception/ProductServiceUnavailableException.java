package com.buy_right_here.cart_service.cart.exception;

public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(Throwable cause) {
        super("Product service is unavailable", cause);
    }
}
