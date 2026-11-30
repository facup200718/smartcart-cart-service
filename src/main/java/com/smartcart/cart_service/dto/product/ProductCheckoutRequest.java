package com.smartcart.cart_service.dto.product;

import java.util.List;
import java.util.UUID;

public record ProductCheckoutRequest(List<Item> items) {
    public record Item(
            UUID productId,
            int quantity
    ) {}
}