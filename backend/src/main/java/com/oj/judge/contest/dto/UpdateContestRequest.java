package com.oj.judge.contest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateContestRequest(
        @Size(max = 160) String title,
        String description,
        Instant startTime,
        Instant endTime,
        @Min(0) @Max(240) Integer penaltyMinutes,
        Boolean published) {
}
