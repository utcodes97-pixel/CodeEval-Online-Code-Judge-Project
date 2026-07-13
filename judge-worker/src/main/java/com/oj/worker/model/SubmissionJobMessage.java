package com.oj.worker.model;

import java.io.Serializable;
import java.util.List;

/**
 * Judging job consumed from RabbitMQ. Mirrors the backend's producer contract.
 */
public record SubmissionJobMessage(
        Long submissionId,
        Long problemId,
        String languageCode,
        String sourceFileName,
        String compileCmd,
        String runCmd,
        String sourceCode,
        int timeLimitMs,
        int memoryLimitMb,
        List<TestCaseData> testCases) implements Serializable {
}
