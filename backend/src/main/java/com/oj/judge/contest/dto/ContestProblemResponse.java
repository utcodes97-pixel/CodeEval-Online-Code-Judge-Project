package com.oj.judge.contest.dto;

public record ContestProblemResponse(
        Long problemId,
        String slug,
        String title,
        String difficulty,
        String label,
        int points,
        int ordering) {
}
