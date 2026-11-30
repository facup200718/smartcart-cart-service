package com.smartcart.cart_service.controller;

import com.smartcart.cart_service.dto.AddCartItemRequest;
import com.smartcart.cart_service.dto.CartResponse;
import com.smartcart.cart_service.dto.UpdateCartItemRequest;
import com.smartcart.cart_service.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse createCart() {
        return cartService.createCart();
    }

    @GetMapping("/{cartId}")
    public CartResponse getCart(@PathVariable UUID cartId) {
        return cartService.getCart(cartId);
    }

    @PostMapping("/{cartId}/items")
    public CartResponse addItem(
            @PathVariable UUID cartId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItem(
                cartId,
                request.productId(),
                request.quantity()
        );
    }

    @PatchMapping("/{cartId}/items/{productId}")
    public CartResponse updateItemQuantity(
            @PathVariable UUID cartId,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return cartService.updateItemQuantity(
                cartId,
                productId,
                request.quantity()
        );
    }

    @DeleteMapping("/{cartId}/items/{productId}")
    public CartResponse removeItem(
            @PathVariable UUID cartId,
            @PathVariable UUID productId
    ) {
        return cartService.removeItem(cartId, productId);
    }

    @DeleteMapping("/{cartId}/items")
    public CartResponse clearCart(@PathVariable UUID cartId) {
        return cartService.clearCart(cartId);
    }
}
