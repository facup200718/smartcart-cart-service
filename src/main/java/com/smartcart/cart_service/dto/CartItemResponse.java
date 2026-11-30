package com.smartcart.cart_service.dto;

import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        int quantity
) {
}
