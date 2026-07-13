package com.oj.judge.contest.dto;

import jakarta.validation.constraints.*;

public record AddContestProblemRequest(
        @NotNull Long problemId,
        @NotBlank @Size(max = 5) String label,
        @Min(1) @Max(10000) Integer points,
        Integer ordering) {
}
