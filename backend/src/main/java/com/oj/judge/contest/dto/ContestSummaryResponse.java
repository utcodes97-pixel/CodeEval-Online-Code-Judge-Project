package com.oj.judge.contest.dto;

import java.time.Instant;

public record ContestSummaryResponse(
        Long id,
        String slug,
        String title,
        String description,
        Instant startTime,
        Instant endTime,
        String status,
        long participantCount,
        long problemCount,
        boolean published) {
}
