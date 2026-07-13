package com.oj.judge.submission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSubmissionRequest(
        @NotNull Long problemId,
        @NotNull Long languageId,
        Long contestId,
        @NotBlank @Size(max = 100_000, message = "Source code exceeds the maximum allowed size")
        String sourceCode) {
}
