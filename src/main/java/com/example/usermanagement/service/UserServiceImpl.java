package com.example.usermanagement.service;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.dto.UserResponse;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.BadRequestException;
import com.example.usermanagement.exception.DuplicateEmailException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String displayEmail = request.email().trim();
        String canonicalEmail = canonicalize(displayEmail);

        if (repository.findByCanonicalEmail(canonicalEmail).isPresent()) {
            throw new DuplicateEmailException();
        }

        User user = new User(request.name(), displayEmail, canonicalEmail, request.role());
        return saveUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return repository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return repository.findAll().stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getByRole(String role) {
        return repository.findByRole(role).stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));

        if (!request.hasUpdates()) {
            throw new BadRequestException("At least one supported field must be supplied");
        }

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new BadRequestException("name must not be blank");
            }
            user.setName(request.name());
        }

        if (request.role() != null) {
            if (request.role().isBlank()) {
                throw new BadRequestException("role must not be blank");
            }
            user.setRole(request.role());
        }

        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new BadRequestException("email must not be blank");
            }
            String displayEmail = request.email().trim();
            String canonicalEmail = canonicalize(displayEmail);
            repository.findByCanonicalEmail(canonicalEmail)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new DuplicateEmailException();
                    });
            user.setEmail(displayEmail);
            user.setCanonicalEmail(canonicalEmail);
        }

        return saveUser(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        repository.delete(user);
        repository.flush();
    }

    private String canonicalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isCanonicalEmailViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            String message = cause.getMessage();
            if (message != null) {
                String normalized = message.toLowerCase(Locale.ROOT);
                if (normalized.contains("uk_users_canonical_email")
                        || normalized.contains("canonical_email")
                        || normalized.contains("23505")) {
                    return true;
                }
            }
            cause = cause.getCause();
        }
        return false;
    }

    private UserResponse saveUser(User user) {
        try {
            return UserResponse.from(repository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            if (isCanonicalEmailViolation(exception)) {
                throw new DuplicateEmailException();
            }
            throw exception;
        }
    }
}
