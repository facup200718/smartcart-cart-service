package com.smartcart.cart_service.repository;

import com.smartcart.cart_service.model.Cart;
import com.smartcart.cart_service.model.CartItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class CartRepositoryIntegrationTest {

    @Container
    static final GenericContainer<?> redis =
            new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
                    .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureRedis(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add(
                "spring.data.redis.port",
                () -> redis.getMappedPort(6379)
        );
    }

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @AfterEach
    void cleanUp() {
        cartRepository.deleteAll();
    }

    @Test
    void saveShouldPersistCartInRedis() {
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, null);
        cart.getItems().add(new CartItem(productId, 3));

        cartRepository.save(cart);

        Cart savedCart = cartRepository.findById(cartId)
                .orElseThrow();

        assertEquals(cartId, savedCart.getId());
        assertNull(savedCart.getUserId());
        assertEquals(1, savedCart.getItems().size());
        assertEquals(productId, savedCart.getItems().get(0).getProductId());
        assertEquals(3, savedCart.getItems().get(0).getQuantity());
    }

    @Test
    void deleteShouldRemoveCartFromRedis() {
        UUID cartId = UUID.randomUUID();

        Cart cart = new Cart(cartId, null);
        cartRepository.save(cart);

        assertTrue(cartRepository.existsById(cartId));

        cartRepository.deleteById(cartId);

        assertFalse(cartRepository.existsById(cartId));
    }

    @Test
    void saveShouldApplyExpirationToCart() {
        UUID cartId = UUID.randomUUID();

        Cart cart = new Cart(cartId, null);
        cartRepository.save(cart);

        String redisKey = "carts:" + cartId;

        Long ttl = stringRedisTemplate.getExpire(
                redisKey,
                TimeUnit.SECONDS
        );

        assertNotNull(ttl);
        assertTrue(
                ttl > 0 && ttl <= 86400,
                "Cart should have a TTL between 1 and 86400 seconds"
        );
    }
}
