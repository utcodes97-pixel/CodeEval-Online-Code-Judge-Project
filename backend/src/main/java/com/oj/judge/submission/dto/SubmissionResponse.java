package com.oj.judge.submission.dto;

import java.time.Instant;

public record SubmissionResponse(
        Long id,
        Long problemId,
        String problemTitle,
        String problemSlug,
        Long contestId,
        String username,
        String language,
        String verdict,
        Integer score,
        Integer timeUsedMs,
        Integer memoryUsedKb,
        Integer passedTests,
        Integer totalTests,
        Integer failedTestIndex,
        String compileOutput,
        String errorMessage,
        Instant createdAt,
        Instant judgedAt) {
}
