package com.oj.judge.problem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.Set;

public record CreateProblemRequest(
        @NotBlank @Size(max = 160) String title,
        @Size(max = 160) String slug,
        @NotBlank String statement,
        String inputFormat,
        String outputFormat,
        String constraints,
        String explanation,
        @NotNull @Pattern(regexp = "EASY|MEDIUM|HARD") String difficulty,
        @Min(100) @Max(20000) Integer timeLimitMs,
        @Min(16) @Max(1024) Integer memoryLimitMb,
        Set<String> tags,
        @Valid List<SampleDto> samples,
        Boolean published) {
}
