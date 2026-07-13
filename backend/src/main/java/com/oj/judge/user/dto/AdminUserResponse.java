package com.oj.judge.user.dto;

import java.time.Instant;

public record AdminUserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String role,
        Integer rating,
        Boolean enabled,
        Boolean emailVerified,
        Instant createdAt) {
}
