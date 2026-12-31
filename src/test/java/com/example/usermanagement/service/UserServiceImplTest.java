package com.example.usermanagement.service;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.DuplicateEmailException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void createCanonicalizesEmail() {
        User saved = new User("Alice", "Alice@Example.com", "alice@example.com", "Admin");

        when(repository.findByCanonicalEmail("alice@example.com")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(User.class))).thenReturn(saved);

        var response = service.create(new CreateUserRequest("Alice", "  Alice@Example.com  ", "Admin"));

        assertEquals("Alice@Example.com", response.email());
    }

    @Test
    void createRejectsDuplicateCanonicalEmail() {
        User existing = new User("Existing", "existing@example.com", "existing@example.com", "Admin");

        when(repository.findByCanonicalEmail("existing@example.com"))
                .thenReturn(Optional.of(existing));

        assertThrows(DuplicateEmailException.class,
                () -> service.create(new CreateUserRequest("Alice", "Existing@Example.com", "Admin")));
    }

    @Test
    void getByIdRejectsMissingUser() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.getById(99L));
    }
}
