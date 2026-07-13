package com.oj.judge.submission.entity;

/**
 * All terminal and transient states a submission can be in.
 */
public enum Verdict {
    PENDING,
    JUDGING,
    ACCEPTED,
    WRONG_ANSWER,
    COMPILATION_ERROR,
    RUNTIME_ERROR,
    TIME_LIMIT_EXCEEDED,
    MEMORY_LIMIT_EXCEEDED,
    OUTPUT_LIMIT_EXCEEDED,
    INTERNAL_ERROR;

    public boolean isTerminal() {
        return this != PENDING && this != JUDGING;
    }
}
