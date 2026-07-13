package com.oj.judge.submission.messaging;

import java.io.Serializable;
import java.util.List;

/**
 * Self-contained judging job published to RabbitMQ. It carries everything the
 * worker needs so the worker never has to query the database.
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
