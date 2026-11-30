package com.smartcart.cart_service.service;

import com.smartcart.cart_service.client.ProductServiceClient;
import com.smartcart.cart_service.dto.CartResponse;
import com.smartcart.cart_service.dto.product.ProductCheckoutResponse;
import com.smartcart.cart_service.exception.CartNotFoundException;
import com.smartcart.cart_service.exception.ProductNotAvailableException;
import com.smartcart.cart_service.model.Cart;
import com.smartcart.cart_service.model.CartItem;
import com.smartcart.cart_service.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private CartService cartService;

    private UUID cartId;
    private UUID productId;
    private Cart cart;

    @BeforeEach
    void setUp() {
        cartId = UUID.randomUUID();
        productId = UUID.randomUUID();

        cart = new Cart(cartId, null);
    }

    @Test
    void createCartShouldPersistAndReturnCart() {
        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.createCart();

        assertNotNull(response.id());
        assertNull(response.userId());
        assertTrue(response.items().isEmpty());
        assertNotNull(response.createdAt());
        assertNotNull(response.updatedAt());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void getCartShouldReturnExistingCart() {
        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        CartResponse response = cartService.getCart(cartId);

        assertEquals(cartId, response.id());
    }

    @Test
    void getCartShouldThrowWhenCartDoesNotExist() {
        when(cartRepository.findById(cartId))
                .thenReturn(Optional.empty());

        assertThrows(
                CartNotFoundException.class,
                () -> cartService.getCart(cartId)
        );
    }

    @Test
    void addItemShouldAddNewProduct() {
        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(productServiceClient.getProductCheckoutDetails(productId, 2))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        "Test Product",
                        new BigDecimal("100.00"),
                        "USD",
                        2,
                        "ACTIVE"
                ));

        CartResponse response = cartService.addItem(
                cartId, productId, 2
        );

        assertEquals(1, response.items().size());
        assertEquals(productId, response.items().get(0).productId());
        assertEquals(2, response.items().get(0).quantity());
    }

    @Test
    void addItemShouldIncreaseExistingProductQuantity() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(productServiceClient.getProductCheckoutDetails(productId, 3))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        "Test Product",
                        new BigDecimal("100.00"),
                        "USD",
                        3,
                        "ACTIVE"
                ));

        CartResponse response = cartService.addItem(
                cartId, productId, 3
        );

        assertEquals(1, response.items().size());
        assertEquals(5, response.items().get(0).quantity());
    }

    @Test
    void addItemShouldRejectInvalidQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addItem(cartId, productId, 0)
        );

        verifyNoInteractions(cartRepository);
    }

    @Test
    void updateItemQuantityShouldReplaceQuantity() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        when(productServiceClient.getProductCheckoutDetails(productId, 7))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        "Test Product",
                        new BigDecimal("19.99"),
                        "USD",
                        7,
                        "ACTIVE"
                ));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.updateItemQuantity(
                cartId, productId, 7
        );

        assertEquals(7, response.items().get(0).quantity());

        verify(productServiceClient)
                .getProductCheckoutDetails(productId, 7);

        verify(cartRepository).save(cart);
    }

    @Test
    void removeItemShouldDeleteProduct() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.removeItem(
                cartId, productId
        );

        assertTrue(response.items().isEmpty());
    }

    @Test
    void clearCartShouldRemoveAllProducts() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.clearCart(cartId);

        assertTrue(response.items().isEmpty());
    }

    @Test
    void updateItemQuantityShouldValidateProductBeforeUpdating() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));

        when(productServiceClient.getProductCheckoutDetails(productId, 5))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        "Test Product",
                        new java.math.BigDecimal("19.99"),
                        "USD",
                        5,
                        "ACTIVE"
                ));

        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.updateItemQuantity(cartId, productId, 5);

        assertEquals(5, response.items().get(0).quantity());

        verify(productServiceClient).getProductCheckoutDetails(productId, 5);
        verify(cartRepository).save(cart);
    }

    @Test
    void updateItemQuantityShouldRejectInactiveProduct() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));

        when(productServiceClient.getProductCheckoutDetails(productId, 5))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        "Test Product",
                        new java.math.BigDecimal("19.99"),
                        "USD",
                        5,
                        "INACTIVE"
                ));

        assertThrows(
                ProductNotAvailableException.class,
                () -> cartService.updateItemQuantity(cartId, productId, 5)
        );

        assertEquals(2, cart.getItems().get(0).getQuantity());
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void updateItemQuantityShouldRejectProductNotFound() {
        cart.getItems().add(new CartItem(productId, 2));

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));

        when(productServiceClient.getProductCheckoutDetails(productId, 5))
                .thenReturn(new ProductCheckoutResponse(
                        productId,
                        null,
                        null,
                        null,
                        5,
                        "NOT_FOUND"
                ));

        assertThrows(
                ProductNotAvailableException.class,
                () -> cartService.updateItemQuantity(cartId, productId, 5)
        );

        assertEquals(2, cart.getItems().get(0).getQuantity());
        verify(cartRepository, never()).save(any(Cart.class));
    }
}
