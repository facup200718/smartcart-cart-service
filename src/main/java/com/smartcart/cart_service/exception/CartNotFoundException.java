package com.smartcart.cart_service.exception;

import java.util.UUID;

public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(UUID cartId) {
        super("Cart not found with ID: " + cartId);
    }
}
