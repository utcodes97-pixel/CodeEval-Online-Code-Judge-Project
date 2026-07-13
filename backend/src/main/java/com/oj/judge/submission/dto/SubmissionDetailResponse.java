package com.oj.judge.submission.dto;

/**
 * Full submission detail including the source code (only returned to the
 * owner or an admin).
 */
public record SubmissionDetailResponse(
        SubmissionResponse submission,
        String sourceCode) {
}
