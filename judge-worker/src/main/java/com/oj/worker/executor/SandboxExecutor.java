package com.oj.worker.executor;

import com.oj.worker.model.CompilationOutcome;
import com.oj.worker.model.ExecutionOutcome;
import com.oj.worker.model.SubmissionJobMessage;

import java.nio.file.Path;

/**
 * Abstraction over the sandbox backend so the judging pipeline can be tested
 * against an in-memory fake without Docker.
 */
public interface SandboxExecutor {

    /**
     * Prepare a workspace (write the source file) and return its host-visible path.
     */
    Workspace prepareWorkspace(SubmissionJobMessage job);

    CompilationOutcome compile(SubmissionJobMessage job, Workspace workspace);

    ExecutionOutcome execute(SubmissionJobMessage job, Workspace workspace, String input);

    void cleanup(Workspace workspace);

    /**
     * A prepared judging workspace. {@code localPath} is the directory as seen by
     * this process; {@code hostPath} is the same directory as the host Docker
     * daemon sees it (used for sibling-container bind mounts).
     */
    record Workspace(Path localPath, String hostPath) {}
}
