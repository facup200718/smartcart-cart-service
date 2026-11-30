package com.smartcart.cart_service.exception;

import java.util.UUID;

public class ProductNotAvailableException extends RuntimeException {

    public ProductNotAvailableException(UUID productId, String status) {
        super("Product " + productId + " is not available. Status: " + status);
    }
}