package com.smartcart.cart_service.service;

import com.smartcart.cart_service.client.ProductServiceClient;
import com.smartcart.cart_service.dto.CartItemResponse;
import com.smartcart.cart_service.dto.CartResponse;
import com.smartcart.cart_service.dto.product.ProductCheckoutResponse;
import com.smartcart.cart_service.exception.CartItemNotFoundException;
import com.smartcart.cart_service.exception.CartNotFoundException;
import com.smartcart.cart_service.exception.ProductNotAvailableException;
import com.smartcart.cart_service.model.Cart;
import com.smartcart.cart_service.model.CartItem;
import com.smartcart.cart_service.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductServiceClient productServiceClient;

    public CartService(
            CartRepository cartRepository,
            ProductServiceClient productServiceClient
    ) {
        this.cartRepository = cartRepository;
        this.productServiceClient = productServiceClient;
    }

    public CartResponse createCart() {
        Cart cart = new Cart(UUID.randomUUID(), null);

        return toResponse(cartRepository.save(cart));
    }

    public CartResponse getCart(UUID cartId) {
        return toResponse(findCart(cartId));
    }

    public CartResponse addItem(UUID cartId, UUID productId, int quantity) {
        validateQuantity(quantity);

        Cart cart = findCart(cartId);

        ProductCheckoutResponse product =
                productServiceClient.getProductCheckoutDetails(
                        productId,
                        quantity
                );

        if (!"ACTIVE".equalsIgnoreCase(product.status())) {
            throw new ProductNotAvailableException(
                    productId,
                    product.status()
            );
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            cart.getItems().add(new CartItem(productId, quantity));
        }

        cart.setUpdatedAt(Instant.now());

        return toResponse(cartRepository.save(cart));
    }

    public CartResponse updateItemQuantity(
            UUID cartId,
            UUID productId,
            int quantity
    ) {
        validateQuantity(quantity);

        Cart cart = findCart(cartId);

        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(productId));

        ProductCheckoutResponse product =
                productServiceClient.getProductCheckoutDetails(
                        productId,
                        quantity
                );

        if (!"ACTIVE".equalsIgnoreCase(product.status())) {
            throw new ProductNotAvailableException(
                    productId,
                    product.status()
            );
        }

        item.setQuantity(quantity);
        cart.setUpdatedAt(Instant.now());

        return toResponse(cartRepository.save(cart));
    }

    public CartResponse removeItem(UUID cartId, UUID productId) {
        Cart cart = findCart(cartId);

        boolean removed = cart.getItems().removeIf(
                item -> item.getProductId().equals(productId)
        );

        if (!removed) {
            throw new CartItemNotFoundException(productId);
        }

        cart.setUpdatedAt(Instant.now());

        return toResponse(cartRepository.save(cart));
    }

    public CartResponse clearCart(UUID cartId) {
        Cart cart = findCart(cartId);

        cart.getItems().clear();
        cart.setUpdatedAt(Instant.now());

        return toResponse(cartRepository.save(cart));
    }

    private Cart findCart(UUID cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
    }

    private CartResponse toResponse(Cart cart) {
        return new CartResponse(
                cart.getId(),
                cart.getUserId(),
                cart.getItems().stream()
                        .map(item -> new CartItemResponse(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList(),
                cart.getCreatedAt(),
                cart.getUpdatedAt()
        );
    }
}