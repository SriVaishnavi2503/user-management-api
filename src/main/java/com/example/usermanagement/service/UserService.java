package com.example.usermanagement.service;

import com.example.usermanagement.dto.CreateUserRequest;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse create(CreateUserRequest request);
    UserResponse getById(Long id);
    List<UserResponse> getAll();
    List<UserResponse> getByRole(String role);
    UserResponse update(Long id, UpdateUserRequest request);
    void delete(Long id);
}
