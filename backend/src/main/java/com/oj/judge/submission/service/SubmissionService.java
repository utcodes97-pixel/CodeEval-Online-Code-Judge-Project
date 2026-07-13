package com.oj.judge.submission.service;

import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ForbiddenException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.contest.service.ContestJudgingService;
import com.oj.judge.language.entity.Language;
import com.oj.judge.language.service.LanguageService;
import com.oj.judge.problem.entity.Problem;
import com.oj.judge.problem.entity.TestCase;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.problem.repository.TestCaseRepository;
import com.oj.judge.security.SecurityUtils;
import com.oj.judge.submission.dto.*;
import com.oj.judge.submission.entity.Submission;
import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.mapper.SubmissionMapper;
import com.oj.judge.submission.messaging.SubmissionJobMessage;
import com.oj.judge.submission.messaging.SubmissionProducer;
import com.oj.judge.submission.messaging.TestCaseData;
import com.oj.judge.submission.repository.SubmissionRepository;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.entity.UserSolvedProblem;
import com.oj.judge.user.entity.UserSolvedProblemId;
import com.oj.judge.user.repository.UserRepository;
import com.oj.judge.user.repository.UserSolvedProblemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final LanguageService languageService;
    private final UserRepository userRepository;
    private final UserSolvedProblemRepository solvedRepository;
    private final SubmissionProducer submissionProducer;
    private final SubmissionMapper submissionMapper;
    private final ContestJudgingService contestJudgingService;

    // ---------------- Submit ----------------

    @Transactional
    public SubmissionResponse submit(Long userId, CreateSubmissionRequest request) {
        Problem problem = problemRepository.findById(request.problemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem", request.problemId()));
        if (!problem.getPublished() && !SecurityUtils.isAdmin()) {
            throw new ForbiddenException("This problem is not available for submissions");
        }
        Language language = languageService.requireById(request.languageId());
        if (!Boolean.TRUE.equals(language.getEnabled())) {
            throw new BadRequestException("Selected language is disabled");
        }
        if (request.contestId() != null) {
            contestJudgingService.assertCanSubmit(request.contestId(), userId, problem.getId());
        }

        List<TestCase> testCases = testCaseRepository.findByProblemIdOrderByOrderingAsc(problem.getId());
        if (testCases.isEmpty()) {
            throw new BadRequestException("This problem has no test cases configured yet");
        }

        Submission submission = Submission.builder()
                .userId(userId)
                .problemId(problem.getId())
                .contestId(request.contestId())
                .languageId(language.getId())
                .sourceCode(request.sourceCode())
                .verdict(Verdict.PENDING)
                .totalTests(testCases.size())
                .build();
        submission = submissionRepository.save(submission);
        problemRepository.incrementTotalSubmissions(problem.getId());

        publishJob(submission, problem, language, testCases);

        User user = userRepository.findById(userId).orElseThrow();
        return submissionMapper.toResponse(submission, problem.getTitle(), problem.getSlug(),
                user.getUsername(), language.getName());
    }

    private void publishJob(Submission submission, Problem problem, Language language, List<TestCase> testCases) {
        int effectiveTime = (int) Math.round(
                problem.getTimeLimitMs() * language.getTimeFactor().doubleValue());
        int effectiveMemory = (int) Math.round(
                problem.getMemoryLimitMb() * language.getMemoryFactor().doubleValue());

        List<TestCaseData> tcData = testCases.stream()
                .map(tc -> new TestCaseData(tc.getOrdering(), tc.getInput(),
                        tc.getExpectedOutput(), tc.getPoints()))
                .toList();

        SubmissionJobMessage job = new SubmissionJobMessage(
                submission.getId(), problem.getId(), language.getCode(), language.getSourceFile(),
                language.getCompileCmd(), language.getRunCmd(), submission.getSourceCode(),
                effectiveTime, effectiveMemory, tcData);
        submissionProducer.publish(job);
    }

    // ---------------- Result handling (called by ResultConsumer) ----------------

    @Transactional
    public void applyResult(Long submissionId, Verdict verdict, int score, Integer timeMs,
                            Integer memoryKb, int passed, int total, Integer failedIndex,
                            String compileOutput, String errorMessage) {
        Submission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            log.warn("Received result for unknown submission {}", submissionId);
            return;
        }
        submission.setVerdict(verdict);
        submission.setScore(score);
        submission.setTimeUsedMs(timeMs);
        submission.setMemoryUsedKb(memoryKb);
        submission.setPassedTests(passed);
        submission.setTotalTests(total);
        submission.setFailedTestIndex(failedIndex);
        submission.setCompileOutput(compileOutput);
        submission.setErrorMessage(errorMessage);
        submission.setJudgedAt(Instant.now());
        submissionRepository.save(submission);

        boolean accepted = verdict == Verdict.ACCEPTED;
        if (accepted) {
            problemRepository.incrementAcceptedSubmissions(submission.getProblemId());
            markSolved(submission.getUserId(), submission.getProblemId());
        }
        if (submission.getContestId() != null) {
            contestJudgingService.recordAttempt(submission.getContestId(), submission.getUserId(),
                    submission.getProblemId(), accepted, submission.getCreatedAt(), score);
        }
        log.info("Submission {} judged: {}", submissionId, verdict);
    }

    private void markSolved(Long userId, Long problemId) {
        UserSolvedProblemId id = new UserSolvedProblemId(userId, problemId);
        if (!solvedRepository.existsById(id)) {
            solvedRepository.save(UserSolvedProblem.builder().id(id).solvedAt(Instant.now()).build());
        }
    }

    // ---------------- Queries ----------------

    @Transactional(readOnly = true)
    public SubmissionDetailResponse getDetail(Long submissionId, Long requesterId, boolean isAdmin) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", submissionId));
        if (!isAdmin && !s.getUserId().equals(requesterId)) {
            throw new ForbiddenException("You may only view your own submissions");
        }
        return new SubmissionDetailResponse(toResponse(s), s.getSourceCode());
    }

    @Transactional(readOnly = true)
    public SubmissionResponse getStatus(Long submissionId) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", submissionId));
        return toResponse(s);
    }

    @Transactional(readOnly = true)
    public PagedResponse<SubmissionSummaryResponse> listForUser(Long userId, Long problemId,
                                                               int page, int size) {
        PageRequest pr = PageRequest.of(page, Math.min(size, 100));
        Page<Submission> result = (problemId == null)
                ? submissionRepository.findByUserIdOrderByCreatedAtDesc(userId, pr)
                : submissionRepository.findByUserIdAndProblemIdOrderByCreatedAtDesc(userId, problemId, pr);
        return PagedResponse.from(result, result.map(this::toSummary).getContent());
    }

    @Transactional(readOnly = true)
    public PagedResponse<SubmissionSummaryResponse> listForProblem(Long problemId, int page, int size) {
        PageRequest pr = PageRequest.of(page, Math.min(size, 100));
        Page<Submission> result = submissionRepository.findByProblemIdOrderByCreatedAtDesc(problemId, pr);
        return PagedResponse.from(result, result.map(this::toSummary).getContent());
    }

    private SubmissionResponse toResponse(Submission s) {
        Problem p = problemRepository.findById(s.getProblemId()).orElse(null);
        String username = userRepository.findById(s.getUserId()).map(User::getUsername).orElse("unknown");
        String language = languageService.requireById(s.getLanguageId()).getName();
        return submissionMapper.toResponse(s,
                p != null ? p.getTitle() : "", p != null ? p.getSlug() : "", username, language);
    }

    private SubmissionSummaryResponse toSummary(Submission s) {
        Problem p = problemRepository.findById(s.getProblemId()).orElse(null);
        String username = userRepository.findById(s.getUserId()).map(User::getUsername).orElse("unknown");
        String language = languageService.requireById(s.getLanguageId()).getName();
        return submissionMapper.toSummary(s,
                p != null ? p.getTitle() : "", p != null ? p.getSlug() : "", username, language);
    }
}
