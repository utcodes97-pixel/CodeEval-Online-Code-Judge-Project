package com.oj.judge.user.dto;

import java.time.Instant;

public record PublicUserResponse(
        Long id,
        String username,
        String fullName,
        String bio,
        String country,
        String avatarUrl,
        Integer rating,
        Integer maxRating,
        long rank,
        long problemsSolved,
        Instant createdAt) {
}
