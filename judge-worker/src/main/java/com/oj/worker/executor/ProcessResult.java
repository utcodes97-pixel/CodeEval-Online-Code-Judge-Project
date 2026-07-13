package com.oj.worker.executor;

/**
 * Low-level result of running an external OS process.
 */
public record ProcessResult(
        int exitCode,
        String stdout,
        String stderr,
        boolean timedOut,
        boolean outputExceeded,
        long durationMs) {
}
