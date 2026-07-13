package com.oj.worker.model;

/**
 * Result of executing the compiled program against a single test case.
 */
public record ExecutionOutcome(
        Status status,
        String stdout,
        String stderr,
        int exitCode,
        long timeMs,
        long memoryKb) {

    public enum Status {
        OK,
        RUNTIME_ERROR,
        TIME_LIMIT_EXCEEDED,
        MEMORY_LIMIT_EXCEEDED,
        OUTPUT_LIMIT_EXCEEDED,
        INTERNAL_ERROR
    }

    public static ExecutionOutcome of(Status status, String stdout, String stderr,
                                      int exitCode, long timeMs, long memoryKb) {
        return new ExecutionOutcome(status, stdout, stderr, exitCode, timeMs, memoryKb);
    }
}
