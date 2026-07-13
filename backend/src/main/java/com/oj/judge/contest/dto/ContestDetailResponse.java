package com.oj.judge.contest.dto;

import java.time.Instant;
import java.util.List;

public record ContestDetailResponse(
        Long id,
        String slug,
        String title,
        String description,
        Instant startTime,
        Instant endTime,
        int penaltyMinutes,
        String status,
        long participantCount,
        boolean published,
        boolean registered,
        List<ContestProblemResponse> problems) {
}
