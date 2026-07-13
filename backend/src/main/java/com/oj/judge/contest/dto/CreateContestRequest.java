package com.oj.judge.contest.dto;

import jakarta.validation.constraints.*;

import java.time.Instant;

public record CreateContestRequest(
        @NotBlank @Size(max = 160) String title,
        @Size(max = 160) String slug,
        String description,
        @NotNull Instant startTime,
        @NotNull Instant endTime,
        @Min(0) @Max(240) Integer penaltyMinutes,
        Boolean published) {
}
