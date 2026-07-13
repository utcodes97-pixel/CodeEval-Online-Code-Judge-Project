package com.oj.judge.leaderboard.dto;

import java.time.Instant;

public record LeaderboardRowResponse(
        long rank,
        Long userId,
        String username,
        int problemsSolved,
        int totalScore,
        int penaltyMinutes,
        Instant lastAcceptedAt) {
}
