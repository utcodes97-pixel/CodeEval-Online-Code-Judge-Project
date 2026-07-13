package com.oj.judge.auth.dto;

/**
 * Returned on successful signup/login/refresh. Contains the token pair plus
 * a minimal user summary so the client can render immediately.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        UserSummary user) {

    public record UserSummary(Long id, String username, String email, String role, Integer rating) {}
}
