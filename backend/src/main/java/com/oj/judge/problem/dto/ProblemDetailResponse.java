package com.oj.judge.problem.dto;

import java.util.List;

public record ProblemDetailResponse(
        Long id,
        String slug,
        String title,
        String statement,
        String inputFormat,
        String outputFormat,
        String constraints,
        String explanation,
        String difficulty,
        int timeLimitMs,
        int memoryLimitMb,
        List<String> tags,
        List<SampleDto> samples,
        int totalSubmissions,
        int acceptedSubmissions,
        double acceptanceRate,
        boolean published) {
}
