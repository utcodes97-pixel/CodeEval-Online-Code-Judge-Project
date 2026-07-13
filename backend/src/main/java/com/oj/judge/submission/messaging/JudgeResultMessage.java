package com.oj.judge.submission.messaging;

import java.io.Serializable;

/**
 * Verdict produced by the worker and published back to the result queue.
 */
public record JudgeResultMessage(
        Long submissionId,
        String verdict,
        int score,
        Integer timeUsedMs,
        Integer memoryUsedKb,
        int passedTests,
        int totalTests,
        Integer failedTestIndex,
        String compileOutput,
        String errorMessage) implements Serializable {
}
