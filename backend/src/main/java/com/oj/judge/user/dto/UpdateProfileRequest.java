package com.oj.judge.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 120) String fullName,
        @Size(max = 500) String bio,
        @Size(max = 80) String country,
        @Size(max = 500) String avatarUrl) {
}
