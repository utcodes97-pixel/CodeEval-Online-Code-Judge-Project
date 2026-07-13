package com.oj.judge.admin.dto;

import java.util.Map;

public record PlatformStatsResponse(
        long totalUsers,
        long totalProblems,
        long publishedProblems,
        long totalContests,
        long totalSubmissions,
        long acceptedSubmissions,
        double overallAcceptanceRate,
        Map<String, Long> submissionsByVerdict) {
}
