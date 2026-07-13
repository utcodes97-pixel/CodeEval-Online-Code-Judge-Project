package com.oj.worker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Judge worker configuration bound from the "oj.judge" prefix.
 *
 * @param workDir       path where the worker writes sources (its own view)
 * @param hostWorkDir   the SAME directory as seen by the host Docker daemon,
 *                      used for sibling-container bind mounts (docker-out-of-docker)
 * @param defaultCpus   CPU quota granted to each sandbox container
 * @param maxOutputBytes hard cap on captured stdout before OUTPUT_LIMIT_EXCEEDED
 * @param compileTimeoutMs wall-clock limit for the compilation step
 * @param pidsLimit     max processes inside the sandbox (fork-bomb guard)
 */
@ConfigurationProperties(prefix = "oj.judge")
public record JudgeProperties(
        String workDir,
        String hostWorkDir,
        double defaultCpus,
        long maxOutputBytes,
        long compileTimeoutMs,
        int pidsLimit,
        int concurrency,
        Images images) {

    public record Images(String cpp, String java, String python) {}

    public String effectiveHostWorkDir() {
        return (hostWorkDir == null || hostWorkDir.isBlank()) ? workDir : hostWorkDir;
    }
}
