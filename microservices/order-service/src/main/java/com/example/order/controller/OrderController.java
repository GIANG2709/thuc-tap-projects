package com.example.order.controller;

import com.example.order.client.CatalogClient;
import com.example.order.client.CatalogClient.ProductSummary;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderStatusRequest;
import com.example.order.entity.CustomerOrder;
import com.example.order.repository.OrderRepository;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository repository;
    private final CatalogClient catalogClient;

    public OrderController(OrderRepository repository, CatalogClient catalogClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
    }

    @GetMapping
    public List<CustomerOrder> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public CustomerOrder findById(@PathVariable Long id) {
        return findOrder(id);
    }

    @PostMapping
    public ResponseEntity<CustomerOrder> create(@Valid @RequestBody OrderRequest request) {
        catalogClient.requireUser(request.userId());
        ProductSummary product = catalogClient.requireProduct(request.productId(), request.quantity());
        CustomerOrder order = new CustomerOrder(
                request.userId(),
                request.productId(),
                request.quantity(),
                product.price().multiply(java.math.BigDecimal.valueOf(request.quantity()))
        );
        CustomerOrder saved = repository.save(order);
        return ResponseEntity.created(URI.create("/api/orders/" + saved.getId())).body(saved);
    }

    @PatchMapping("/{id}/status")
    public CustomerOrder updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request
    ) {
        CustomerOrder order = findOrder(id);
        order.setStatus(request.status().toUpperCase());
        return repository.save(order);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(findOrder(id));
        return ResponseEntity.noContent().build();
    }

    private CustomerOrder findOrder(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Order not found"));
    }
}
