package com.oj.judge.submission.dto;

import java.time.Instant;

/**
 * Compact submission row for history tables (no source code / compile output).
 */
public record SubmissionSummaryResponse(
        Long id,
        Long problemId,
        String problemTitle,
        String problemSlug,
        String username,
        String language,
        String verdict,
        Integer score,
        Integer timeUsedMs,
        Integer memoryUsedKb,
        Instant createdAt) {
}
