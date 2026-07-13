package com.oj.worker;

import com.oj.worker.executor.SandboxExecutor;
import com.oj.worker.model.*;
import com.oj.worker.service.JudgeService;
import com.oj.worker.service.OutputComparator;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JudgeServiceTest {

    private SubmissionJobMessage job(List<TestCaseData> cases) {
        return new SubmissionJobMessage(1L, 1L, "cpp", "Main.cpp",
                "compile", "run", "int main(){}", 2000, 256, cases);
    }

    @Test
    void allTestsPassingYieldsAccepted() {
        var cases = List.of(new TestCaseData(0, "2 3", "5", 0), new TestCaseData(1, "1 1", "2", 0));
        JudgeService service = new JudgeService(new FakeSandbox(true, i -> i == 0 ? "5" : "2"), new OutputComparator());

        JudgeResultMessage result = service.judge(job(cases));

        assertThat(result.verdict()).isEqualTo(Verdict.ACCEPTED.name());
        assertThat(result.passedTests()).isEqualTo(2);
        assertThat(result.score()).isEqualTo(100);
    }

    @Test
    void mismatchYieldsWrongAnswerOnFailingIndex() {
        var cases = List.of(new TestCaseData(0, "2 3", "5", 0), new TestCaseData(1, "1 1", "2", 0));
        JudgeService service = new JudgeService(new FakeSandbox(true, i -> i == 0 ? "5" : "99"), new OutputComparator());

        JudgeResultMessage result = service.judge(job(cases));

        assertThat(result.verdict()).isEqualTo(Verdict.WRONG_ANSWER.name());
        assertThat(result.passedTests()).isEqualTo(1);
        assertThat(result.failedTestIndex()).isEqualTo(1);
    }

    @Test
    void compilationFailureShortCircuits() {
        var cases = List.of(new TestCaseData(0, "x", "y", 0));
        JudgeService service = new JudgeService(new FakeSandbox(false, i -> ""), new OutputComparator());

        JudgeResultMessage result = service.judge(job(cases));

        assertThat(result.verdict()).isEqualTo(Verdict.COMPILATION_ERROR.name());
        assertThat(result.passedTests()).isZero();
    }

    /** In-memory sandbox that never touches Docker. */
    private static class FakeSandbox implements SandboxExecutor {
        private final boolean compiles;
        private final java.util.function.IntFunction<String> outputByIndex;
        private int callIndex = 0;

        FakeSandbox(boolean compiles, java.util.function.IntFunction<String> outputByIndex) {
            this.compiles = compiles;
            this.outputByIndex = outputByIndex;
        }

        @Override public Workspace prepareWorkspace(SubmissionJobMessage job) {
            return new Workspace(Path.of("/tmp/fake"), "/tmp/fake");
        }
        @Override public CompilationOutcome compile(SubmissionJobMessage job, Workspace ws) {
            return compiles ? CompilationOutcome.ok() : CompilationOutcome.failed("error");
        }
        @Override public ExecutionOutcome execute(SubmissionJobMessage job, Workspace ws, String input) {
            String out = outputByIndex.apply(callIndex++);
            return ExecutionOutcome.of(ExecutionOutcome.Status.OK, out, "", 0, 10, 1024);
        }
        @Override public void cleanup(Workspace ws) { /* no-op */ }
    }
}
