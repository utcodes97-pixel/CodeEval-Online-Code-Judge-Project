package com.oj.judge.problem.dto;

import jakarta.validation.constraints.NotNull;

public record SampleDto(
        Integer ordering,
        @NotNull String input,
        @NotNull String output,
        String explanation) {
}
