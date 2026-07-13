package com.oj.judge.user.dto;

import java.time.Instant;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String bio,
        String country,
        String avatarUrl,
        String role,
        Integer rating,
        Integer maxRating,
        long rank,
        long problemsSolved,
        Instant createdAt) {
}
