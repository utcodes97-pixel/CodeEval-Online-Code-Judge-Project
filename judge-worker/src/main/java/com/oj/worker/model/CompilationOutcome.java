package com.oj.worker.model;

public record CompilationOutcome(boolean success, String output) {
    public static CompilationOutcome ok() { return new CompilationOutcome(true, ""); }
    public static CompilationOutcome failed(String output) { return new CompilationOutcome(false, output); }
}
