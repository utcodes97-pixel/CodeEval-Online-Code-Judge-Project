package com.oj.judge.problem.dto;

import jakarta.validation.constraints.NotNull;

public record TestCaseDto(
        Long id,
        Integer ordering,
        @NotNull String input,
        @NotNull String expectedOutput,
        Integer points,
        Boolean isSample) {
}
