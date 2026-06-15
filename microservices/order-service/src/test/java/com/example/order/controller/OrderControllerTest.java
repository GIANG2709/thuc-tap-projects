package com.example.order.controller;

import com.example.order.client.CatalogClient;
import com.example.order.client.CatalogClient.ProductSummary;
import com.example.order.client.CatalogClient.UserSummary;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderStatusRequest;
import com.example.order.entity.CustomerOrder;
import com.example.order.repository.OrderRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private OrderController controller;

    @Test
    void createsOrderUsingPriceFromProductService() {
        when(catalogClient.requireUser(1L))
                .thenReturn(new UserSummary(1L, "Nguyen Van A", "a@example.com"));
        when(catalogClient.requireProduct(2L, 3))
                .thenReturn(new ProductSummary(2L, "Laptop", new BigDecimal("15000000"), 10));
        when(repository.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.create(new OrderRequest(1L, 2L, 3));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTotalPrice()).isEqualByComparingTo("45000000");
        assertThat(response.getBody().getStatus()).isEqualTo("CREATED");
        verify(catalogClient).requireUser(1L);
        verify(catalogClient).requireProduct(2L, 3);
    }

    @Test
    void doesNotSaveWhenUserIsInvalid() {
        when(catalogClient.requireUser(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist"));

        assertThatThrownBy(() -> controller.create(new OrderRequest(99L, 2L, 1)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User does not exist");

        verify(repository, never()).save(any());
        verify(catalogClient, never()).requireProduct(any(), any(Integer.class));
    }

    @Test
    void doesNotSaveWhenStockIsInsufficient() {
        when(catalogClient.requireUser(1L))
                .thenReturn(new UserSummary(1L, "User", "user@example.com"));
        when(catalogClient.requireProduct(2L, 20))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient stock"));

        assertThatThrownBy(() -> controller.create(new OrderRequest(1L, 2L, 20)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Insufficient stock");

        verify(repository, never()).save(any());
    }

    @Test
    void updatesOrderStatus() {
        CustomerOrder order = new CustomerOrder(1L, 2L, 1, new BigDecimal("1000"));
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.save(order)).thenReturn(order);

        CustomerOrder updated = controller.updateStatus(1L, new OrderStatusRequest("confirmed"));

        assertThat(updated.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    void rejectsMissingOrder() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Order not found");
    }
}
