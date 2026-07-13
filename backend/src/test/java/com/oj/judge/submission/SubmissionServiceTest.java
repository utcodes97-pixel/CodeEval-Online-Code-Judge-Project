package com.oj.judge.submission;

import com.oj.judge.contest.service.ContestJudgingService;
import com.oj.judge.language.service.LanguageService;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.problem.repository.TestCaseRepository;
import com.oj.judge.submission.entity.Submission;
import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.mapper.SubmissionMapper;
import com.oj.judge.submission.messaging.SubmissionProducer;
import com.oj.judge.submission.repository.SubmissionRepository;
import com.oj.judge.submission.service.SubmissionService;
import com.oj.judge.user.repository.UserRepository;
import com.oj.judge.user.repository.UserSolvedProblemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock SubmissionRepository submissionRepository;
    @Mock ProblemRepository problemRepository;
    @Mock TestCaseRepository testCaseRepository;
    @Mock LanguageService languageService;
    @Mock UserRepository userRepository;
    @Mock UserSolvedProblemRepository solvedRepository;
    @Mock SubmissionProducer submissionProducer;
    @Mock ContestJudgingService contestJudgingService;

    @InjectMocks SubmissionService submissionService;

    @org.mockito.Spy SubmissionMapper submissionMapper = new SubmissionMapper();

    @Test
    void applyAcceptedResultMarksSolvedAndUpdatesProblem() {
        Submission s = Submission.builder().id(1L).userId(2L).problemId(3L)
                .languageId(1L).sourceCode("x").verdict(Verdict.PENDING)
                .createdAt(Instant.now()).totalTests(4).build();
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(s));
        when(solvedRepository.existsById(any())).thenReturn(false);

        submissionService.applyResult(1L, Verdict.ACCEPTED, 100, 12, 2048, 4, 4, null, null, null);

        verify(problemRepository).incrementAcceptedSubmissions(3L);
        verify(solvedRepository).save(any());
        verify(contestJudgingService, never()).recordAttempt(any(), any(), any(), anyBoolean(), any(), anyInt());
    }

    @Test
    void applyWrongAnswerDoesNotMarkSolved() {
        Submission s = Submission.builder().id(2L).userId(2L).problemId(3L)
                .languageId(1L).sourceCode("x").verdict(Verdict.PENDING)
                .createdAt(Instant.now()).totalTests(4).build();
        when(submissionRepository.findById(2L)).thenReturn(Optional.of(s));

        submissionService.applyResult(2L, Verdict.WRONG_ANSWER, 0, 12, 2048, 1, 4, 1, null, null);

        verify(problemRepository, never()).incrementAcceptedSubmissions(any());
        verify(solvedRepository, never()).save(any());
    }
}
