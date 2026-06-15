package com.example.user.controller;

import com.example.user.dto.UserRequest;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import java.util.List;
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
class UserControllerTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserController controller;

    @Test
    void createsUser() {
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.create(new UserRequest("Nguyen Van A", "a@example.com"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Nguyen Van A");
        assertThat(response.getBody().getEmail()).isEqualTo("a@example.com");
    }

    @Test
    void updatesExistingUser() {
        User user = new User("Old Name", "old@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);

        User updated = controller.update(1L, new UserRequest("New Name", "new@example.com"));

        assertThat(updated.getName()).isEqualTo("New Name");
        assertThat(updated.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void returnsAllUsers() {
        when(repository.findAll()).thenReturn(List.of(
                new User("User One", "one@example.com"),
                new User("User Two", "two@example.com")
        ));

        assertThat(controller.findAll()).hasSize(2);
    }

    @Test
    void rejectsMissingUser() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void deletesExistingUser() {
        User user = new User("User", "user@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(user));

        assertThat(controller.delete(1L).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(repository).delete(user);
    }
}
