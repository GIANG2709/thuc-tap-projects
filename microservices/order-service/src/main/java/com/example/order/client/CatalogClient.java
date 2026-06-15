package com.example.order.client;

import java.math.BigDecimal;
import java.net.URI;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CatalogClient {

    private final LoadBalancerClient loadBalancerClient;

    public CatalogClient(LoadBalancerClient loadBalancerClient) {
        this.loadBalancerClient = loadBalancerClient;
    }

    public UserSummary requireUser(Long userId) {
        try {
            UserSummary user = RestClient.create().get()
                    .uri(serviceUri("user-service", "/api/users/" + userId))
                    .retrieve()
                    .body(UserSummary.class);
            if (user == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "User service returned no data");
            }
            return user;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist");
            }
            throw unavailable("user-service", exception);
        } catch (RestClientException exception) {
            throw unavailable("user-service", exception);
        }
    }

    public ProductSummary requireProduct(Long productId, int quantity) {
        try {
            ProductSummary product = RestClient.create().get()
                    .uri(serviceUri("product-service", "/api/products/" + productId))
                    .retrieve()
                    .body(ProductSummary.class);
            if (product == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Product service returned no data");
            }
            if (product.stock() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock. Available: " + product.stock()
                );
            }
            return product;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product does not exist");
            }
            throw unavailable("product-service", exception);
        } catch (RestClientException exception) {
            throw unavailable("product-service", exception);
        }
    }

    private ResponseStatusException unavailable(String service, Exception cause) {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                service + " is currently unavailable",
                cause
        );
    }

    private URI serviceUri(String serviceId, String path) {
        ServiceInstance instance = loadBalancerClient.choose(serviceId);
        if (instance == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No available instance for " + serviceId
            );
        }
        return instance.getUri().resolve(path);
    }

    public record UserSummary(Long id, String name, String email) {
    }

    public record ProductSummary(Long id, String name, BigDecimal price, Integer stock) {
    }
}
