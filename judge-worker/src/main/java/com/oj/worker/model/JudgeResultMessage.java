package com.oj.worker.model;

import java.io.Serializable;

/**
 * Verdict published back to the backend's result queue.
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
