package com.ayush.myApp.dto;

import com.ayush.myApp.model.Role;

import java.time.Instant;

public record UserResponse(Long id, String username, String email, Role role, Instant createdAt) {
}
