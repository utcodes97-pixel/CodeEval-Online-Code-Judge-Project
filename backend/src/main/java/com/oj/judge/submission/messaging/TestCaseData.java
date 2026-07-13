package com.oj.judge.submission.messaging;

/**
 * A single test case shipped to the judge worker inside a job message.
 */
public record TestCaseData(int index, String input, String expectedOutput, int points) {
}
