package com.smartcart.cart_service.controller;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;
import com.smartcart.cart_service.dto.AddCartItemRequest;
import com.smartcart.cart_service.dto.CartResponse;
import com.smartcart.cart_service.dto.CartItemResponse;
import com.smartcart.cart_service.dto.UpdateCartItemRequest;
import com.smartcart.cart_service.exception.CartNotFoundException;
import com.smartcart.cart_service.service.CartService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CartService cartService;

    private final UUID cartId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    private CartResponse sampleCart() {
        return new CartResponse(
                cartId,
                null,
                List.of(new CartItemResponse(productId, 2)),
                Instant.now(),
                Instant.now()
        );
    }

    @Test
    void createCartShouldReturn201() throws Exception {
        when(cartService.createCart()).thenReturn(sampleCart());

        mockMvc.perform(post("/api/v1/carts"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(cartId.toString()))
                .andExpect(jsonPath("$.userId").doesNotExist());

        verify(cartService).createCart();
    }

    @Test
    void getCartShouldReturn200() throws Exception {
        when(cartService.getCart(cartId)).thenReturn(sampleCart());

        mockMvc.perform(get("/api/v1/carts/{cartId}", cartId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cartId.toString()));
    }

    @Test
    void addItemShouldReturn200() throws Exception {
        when(cartService.addItem(cartId, productId, 2))
                .thenReturn(sampleCart());

        AddCartItemRequest request =
                new AddCartItemRequest(productId, 2);

        mockMvc.perform(post("/api/v1/carts/{cartId}/items", cartId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void addItemShouldRejectZeroQuantity() throws Exception {
        AddCartItemRequest request =
                new AddCartItemRequest(productId, 0);

        mockMvc.perform(post("/api/v1/carts/{cartId}/items", cartId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void updateItemShouldReturn200() throws Exception {
        when(cartService.updateItemQuantity(cartId, productId, 5))
                .thenReturn(sampleCart());

        UpdateCartItemRequest request =
                new UpdateCartItemRequest(5);

        mockMvc.perform(patch(
                        "/api/v1/carts/{cartId}/items/{productId}",
                        cartId, productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(cartService).updateItemQuantity(cartId, productId, 5);
    }

    @Test
    void removeItemShouldReturn200() throws Exception {
        when(cartService.removeItem(cartId, productId))
                .thenReturn(sampleCart());

        mockMvc.perform(delete(
                        "/api/v1/carts/{cartId}/items/{productId}",
                        cartId, productId))
                .andExpect(status().isOk());

        verify(cartService).removeItem(cartId, productId);
    }

    @Test
    void clearCartShouldReturn200() throws Exception {
        when(cartService.clearCart(cartId))
                .thenReturn(sampleCart());

        mockMvc.perform(delete("/api/v1/carts/{cartId}/items", cartId))
                .andExpect(status().isOk());

        verify(cartService).clearCart(cartId);
    }

    @Test
    void getCartShouldReturn404WhenNotFound() throws Exception {
        when(cartService.getCart(cartId))
                .thenThrow(new CartNotFoundException(cartId));

        mockMvc.perform(get("/api/v1/carts/{cartId}", cartId))
                .andExpect(status().isNotFound());
    }
}