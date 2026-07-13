package com.oj.judge.user.dto;

import java.util.Map;

public record UserStatsResponse(
        long totalSubmissions,
        long acceptedSubmissions,
        long problemsSolved,
        double acceptanceRate,
        Map<String, Long> solvedByDifficulty,
        Map<String, Long> submissionsByVerdict) {
}
