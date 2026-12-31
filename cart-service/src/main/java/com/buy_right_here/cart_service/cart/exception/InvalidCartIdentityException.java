package com.buy_right_here.cart_service.cart.exception;

public class InvalidCartIdentityException extends RuntimeException {

    public InvalidCartIdentityException() {
        super("Authenticated token does not contain a user subject");
    }
}
