package com.oj.worker.service;

import com.oj.worker.executor.SandboxExecutor;
import com.oj.worker.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates the end-to-end judging pipeline for a single submission:
 * compile once, then run every test case, short-circuiting on the first
 * failure and aggregating time/memory usage into a final verdict.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeService {

    private final SandboxExecutor sandbox;
    private final OutputComparator comparator;

    public JudgeResultMessage judge(SubmissionJobMessage job) {
        int total = job.testCases() == null ? 0 : job.testCases().size();
        SandboxExecutor.Workspace workspace = null;
        try {
            workspace = sandbox.prepareWorkspace(job);

            CompilationOutcome compilation = sandbox.compile(job, workspace);
            if (!compilation.success()) {
                return new JudgeResultMessage(job.submissionId(), Verdict.COMPILATION_ERROR.name(),
                        0, null, null, 0, total, null, compilation.output(), null);
            }

            long maxTime = 0;
            long maxMemory = 0;
            int passed = 0;
            int score = 0;
            List<TestCaseData> cases = job.testCases();

            for (int i = 0; i < total; i++) {
                TestCaseData tc = cases.get(i);
                ExecutionOutcome outcome = sandbox.execute(job, workspace, tc.input());
                maxTime = Math.max(maxTime, outcome.timeMs());
                maxMemory = Math.max(maxMemory, outcome.memoryKb());

                Verdict failure = toFailureVerdict(outcome.status());
                if (failure != null) {
                    return partial(job, failure, score, (int) maxTime, (int) maxMemory,
                            passed, total, tc.index(), errorFor(outcome));
                }
                if (!comparator.matches(tc.expectedOutput(), outcome.stdout())) {
                    return partial(job, Verdict.WRONG_ANSWER, score, (int) maxTime, (int) maxMemory,
                            passed, total, tc.index(), null);
                }
                passed++;
                score += tc.points();
            }

            // All tests passed. If no per-test points were configured, award a flat 100.
            int finalScore = score > 0 ? score : (total > 0 ? 100 : 0);
            return new JudgeResultMessage(job.submissionId(), Verdict.ACCEPTED.name(),
                    finalScore, (int) maxTime, (int) maxMemory, passed, total, null, null, null);

        } catch (Exception ex) {
            log.error("Internal error judging submission {}: {}", job.submissionId(), ex.getMessage(), ex);
            return new JudgeResultMessage(job.submissionId(), Verdict.INTERNAL_ERROR.name(),
                    0, null, null, 0, total, null, null, "Internal judge error: " + ex.getMessage());
        } finally {
            if (workspace != null) {
                sandbox.cleanup(workspace);
            }
        }
    }

    private JudgeResultMessage partial(SubmissionJobMessage job, Verdict verdict, int score,
                                       int timeMs, int memoryKb, int passed, int total,
                                       int failedIndex, String errorMessage) {
        return new JudgeResultMessage(job.submissionId(), verdict.name(), score, timeMs, memoryKb,
                passed, total, failedIndex, null, errorMessage);
    }

    private Verdict toFailureVerdict(ExecutionOutcome.Status status) {
        return switch (status) {
            case OK -> null;
            case TIME_LIMIT_EXCEEDED -> Verdict.TIME_LIMIT_EXCEEDED;
            case MEMORY_LIMIT_EXCEEDED -> Verdict.MEMORY_LIMIT_EXCEEDED;
            case OUTPUT_LIMIT_EXCEEDED -> Verdict.OUTPUT_LIMIT_EXCEEDED;
            case RUNTIME_ERROR -> Verdict.RUNTIME_ERROR;
            case INTERNAL_ERROR -> Verdict.INTERNAL_ERROR;
        };
    }

    private String errorFor(ExecutionOutcome outcome) {
        if (outcome.status() == ExecutionOutcome.Status.RUNTIME_ERROR) {
            return outcome.stderr();
        }
        return null;
    }
}
