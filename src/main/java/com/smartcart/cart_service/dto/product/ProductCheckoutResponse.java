package com.smartcart.cart_service.dto.product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCheckoutResponse(
        UUID productId,
        String name,
        BigDecimal unitPrice,
        String currency,
        int quantity,
        String status
) {}