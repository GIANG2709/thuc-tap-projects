package com.example.product.controller;

import com.example.product.dto.ProductRequest;
import com.example.product.entity.Product;
import com.example.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductController controller;

    @Test
    void createsProduct() {
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.create(new ProductRequest("Laptop", new BigDecimal("15000000"), 10));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Laptop");
        assertThat(response.getBody().getStock()).isEqualTo(10);
    }

    @Test
    void updatesProduct() {
        Product product = new Product("Old", BigDecimal.ONE, 1);
        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(repository.save(product)).thenReturn(product);

        Product updated = controller.update(
                1L,
                new ProductRequest("New", new BigDecimal("250000"), 8)
        );

        assertThat(updated.getName()).isEqualTo("New");
        assertThat(updated.getPrice()).isEqualByComparingTo("250000");
        assertThat(updated.getStock()).isEqualTo(8);
    }

    @Test
    void rejectsMissingProduct() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    void deletesExistingProduct() {
        Product product = new Product("Laptop", new BigDecimal("1000"), 2);
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        assertThat(controller.delete(1L).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(repository).delete(product);
    }
}
