package com.oj.worker.service;

import org.springframework.stereotype.Component;

/**
 * Token/line based output comparison that ignores trailing whitespace on each
 * line and trailing blank lines — the conventional "diff -w"-style leniency
 * used by most online judges for standard-output problems.
 */
@Component
public class OutputComparator {

    public boolean matches(String expected, String actual) {
        return normalize(expected).equals(normalize(actual));
    }

    private String normalize(String text) {
        if (text == null) return "";
        String[] lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(stripTrailing(line)).append('\n');
        }
        // Drop trailing blank lines.
        String joined = sb.toString();
        int end = joined.length();
        while (end > 0 && (joined.charAt(end - 1) == '\n')) {
            end--;
        }
        return joined.substring(0, end);
    }

    private String stripTrailing(String s) {
        int end = s.length();
        while (end > 0 && Character.isWhitespace(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(0, end);
    }
}
