package com.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
        @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
        String name,

        @Pattern(regexp = ".*\\S.*", message = "email must not be blank")
        @Email(message = "must be a valid email address")
        String email,

        @Pattern(regexp = ".*\\S.*", message = "role must not be blank")
        @Size(min = 2, max = 50, message = "role must be between 2 and 50 characters")
        String role
) {
    public boolean hasUpdates() {
        return name != null || email != null || role != null;
    }
}
