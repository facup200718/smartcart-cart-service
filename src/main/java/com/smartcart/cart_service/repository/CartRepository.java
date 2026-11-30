package com.smartcart.cart_service.repository;

import com.smartcart.cart_service.model.Cart;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CartRepository extends CrudRepository<Cart, UUID> {
}