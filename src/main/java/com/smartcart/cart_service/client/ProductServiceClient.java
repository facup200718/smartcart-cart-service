package com.smartcart.cart_service.client;

import com.smartcart.cart_service.dto.product.ProductCheckoutRequest;
import com.smartcart.cart_service.dto.product.ProductCheckoutResponse;
import com.smartcart.cart_service.exception.ProductServiceUnavailableException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(RestClient productRestClient) {
        this.restClient = productRestClient;
    }

    public ProductCheckoutResponse getProductCheckoutDetails(
            UUID productId,
            int quantity
    ) {
        ProductCheckoutRequest request = new ProductCheckoutRequest(
                List.of(new ProductCheckoutRequest.Item(productId, quantity))
        );

        try {
            List<ProductCheckoutResponse> responses = restClient.post()
                    .uri("/api/v1/products/checkout-details")
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (responses == null || responses.isEmpty()) {
                throw new ProductServiceUnavailableException(
                        "Product Service returned an empty response"
                );
            }

            return responses.stream()
                    .filter(response -> productId.equals(response.productId()))
                    .findFirst()
                    .orElseThrow(() -> new ProductServiceUnavailableException(
                            "Product Service did not return the requested product"
                    ));

        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException(
                    "Could not communicate with Product Service",
                    exception
            );
        }
    }
}