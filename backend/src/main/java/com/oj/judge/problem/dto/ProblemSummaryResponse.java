package com.oj.judge.problem.dto;

import java.util.List;

/**
 * Compact projection used in problem lists (no statement / test cases).
 */
public record ProblemSummaryResponse(
        Long id,
        String slug,
        String title,
        String difficulty,
        List<String> tags,
        int totalSubmissions,
        int acceptedSubmissions,
        double acceptanceRate,
        boolean published) {
}
