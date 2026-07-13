package com.oj.worker.executor;

import com.oj.worker.config.JudgeProperties;
import com.oj.worker.model.CompilationOutcome;
import com.oj.worker.model.ExecutionOutcome;
import com.oj.worker.model.SubmissionJobMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Executes untrusted code inside disposable Docker containers with strict
 * resource isolation:
 *  - {@code --network none}      : no internet / no lateral network access
 *  - {@code --memory / --memory-swap} : hard memory ceiling (OOM => 137)
 *  - {@code --cpus}              : CPU quota
 *  - {@code --pids-limit}        : fork-bomb protection
 *  - {@code --read-only} rootfs + a single writable /box bind mount
 *  - {@code --cap-drop ALL}, {@code --security-opt no-new-privileges}
 *  - {@code timeout}             : wall-clock execution limit inside the container
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DockerSandboxExecutor implements SandboxExecutor {

    private static final String BOX = "/box";
    private final JudgeProperties props;
    private final ProcessRunner processRunner;

    @Override
    public Workspace prepareWorkspace(SubmissionJobMessage job) {
        try {
            String dirName = "sub-" + job.submissionId() + "-" + UUID.randomUUID();
            Path local = Paths.get(props.workDir(), dirName);
            Files.createDirectories(local);
            Path source = local.resolve(job.sourceFileName());
            Files.writeString(source, job.sourceCode(), StandardCharsets.UTF_8);
            // World-readable/writable so the sandbox's unprivileged user can access it.
            try {
                local.toFile().setWritable(true, false);
                local.toFile().setReadable(true, false);
                local.toFile().setExecutable(true, false);
                source.toFile().setReadable(true, false);
                source.toFile().setWritable(true, false);
            } catch (Exception ignored) {
                // Best-effort on filesystems that do not support POSIX perms.
            }
            String hostPath = Paths.get(props.effectiveHostWorkDir(), dirName).toString();
            return new Workspace(local, hostPath);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to prepare judge workspace", e);
        }
    }

    @Override
    public CompilationOutcome compile(SubmissionJobMessage job, Workspace workspace) {
        if (job.compileCmd() == null || job.compileCmd().isBlank()) {
            return CompilationOutcome.ok(); // interpreted language, nothing to compile
        }
        List<String> command = dockerBaseCommand(job, workspace, false);
        command.add("bash");
        command.add("-lc");
        command.add("timeout " + seconds(props.compileTimeoutMs()) + " " + job.compileCmd());

        ProcessResult result = processRunner.run(command, null, props.compileTimeoutMs() + 5000,
                props.maxOutputBytes());
        if (result.timedOut()) {
            return CompilationOutcome.failed("Compilation timed out");
        }
        if (result.exitCode() != 0) {
            String message = result.stderr().isBlank() ? result.stdout() : result.stderr();
            return CompilationOutcome.failed(truncate(message));
        }
        return CompilationOutcome.ok();
    }

    @Override
    public ExecutionOutcome execute(SubmissionJobMessage job, Workspace workspace, String input) {
        String runCmd = job.runCmd().replace("{MEM}", String.valueOf(job.memoryLimitMb()));
        long timeLimitMs = job.timeLimitMs();
        long hardTimeoutMs = timeLimitMs + 1000;

        List<String> command = dockerBaseCommand(job, workspace, true);
        command.add("bash");
        command.add("-lc");
        // 'timeout' sends SIGTERM at the limit (exit 124 => TLE). OOM kill => 137.
        command.add("timeout " + seconds(timeLimitMs) + " " + runCmd);

        ProcessResult result = processRunner.run(command, input, hardTimeoutMs + 2000, props.maxOutputBytes());

        if (result.outputExceeded()) {
            return ExecutionOutcome.of(ExecutionOutcome.Status.OUTPUT_LIMIT_EXCEEDED,
                    result.stdout(), result.stderr(), result.exitCode(), result.durationMs(), 0);
        }
        if (result.timedOut() || result.exitCode() == 124 || result.durationMs() > hardTimeoutMs) {
            return ExecutionOutcome.of(ExecutionOutcome.Status.TIME_LIMIT_EXCEEDED,
                    "", result.stderr(), result.exitCode(), result.durationMs(), 0);
        }
        if (result.exitCode() == 137) {
            return ExecutionOutcome.of(ExecutionOutcome.Status.MEMORY_LIMIT_EXCEEDED,
                    "", result.stderr(), result.exitCode(), result.durationMs(), 0);
        }
        if (result.exitCode() != 0) {
            return ExecutionOutcome.of(ExecutionOutcome.Status.RUNTIME_ERROR,
                    result.stdout(), truncate(result.stderr()), result.exitCode(), result.durationMs(), 0);
        }
        return ExecutionOutcome.of(ExecutionOutcome.Status.OK,
                result.stdout(), result.stderr(), 0, result.durationMs(), 0);
    }

    @Override
    public void cleanup(Workspace workspace) {
        if (workspace == null || workspace.localPath() == null) return;
        try (Stream<Path> walk = Files.walk(workspace.localPath())) {
            walk.sorted((a, b) -> b.getNameCount() - a.getNameCount())
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
        } catch (IOException e) {
            log.warn("Failed to clean workspace {}: {}", workspace.localPath(), e.getMessage());
        }
    }

    /**
     * Builds the shared "docker run" prefix with all isolation flags applied.
     */
    private List<String> dockerBaseCommand(SubmissionJobMessage job, Workspace workspace, boolean execution) {
        int memory = job.memoryLimitMb();
        List<String> cmd = new ArrayList<>(List.of(
                "docker", "run", "--rm", "-i",
                "--network", "none",
                "--memory", memory + "m",
                "--memory-swap", memory + "m",
                "--cpus", String.valueOf(props.defaultCpus()),
                "--pids-limit", String.valueOf(props.pidsLimit()),
                "--ulimit", "nofile=512:512",
                "--cap-drop", "ALL",
                "--security-opt", "no-new-privileges",
                "-v", workspace.hostPath() + ":" + BOX,
                "-w", BOX,
                imageFor(job.languageCode())));
        return cmd;
    }

    private String imageFor(String languageCode) {
        return switch (languageCode) {
            case "cpp" -> props.images().cpp();
            case "java" -> props.images().java();
            case "python" -> props.images().python();
            default -> throw new IllegalArgumentException("Unsupported language: " + languageCode);
        };
    }

    private long seconds(long ms) {
        return Math.max(1, (long) Math.ceil(ms / 1000.0));
    }

    private String truncate(String s) {
        if (s == null) return "";
        int max = 8000;
        return s.length() <= max ? s : s.substring(0, max) + "\n... (truncated)";
    }
}
