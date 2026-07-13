package com.oj.judge.contest.service;

import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ForbiddenException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.contest.entity.Contest;
import com.oj.judge.contest.entity.ContestProblem;
import com.oj.judge.contest.entity.ContestProblemState;
import com.oj.judge.contest.repository.ContestParticipantRepository;
import com.oj.judge.contest.repository.ContestProblemRepository;
import com.oj.judge.contest.repository.ContestProblemStateRepository;
import com.oj.judge.contest.repository.ContestRepository;
import com.oj.judge.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Encapsulates the contest rules invoked during submission and judging so the
 * submission module has no direct dependency on contest internals.
 */
@Service
@RequiredArgsConstructor
public class ContestJudgingService {

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestParticipantRepository participantRepository;
    private final ContestProblemStateRepository stateRepository;
    private final LeaderboardService leaderboardService;

    /**
     * Validates that a user may submit to a problem within a contest at submit time.
     */
    @Transactional(readOnly = true)
    public void assertCanSubmit(Long contestId, Long userId, Long problemId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", contestId));
        Instant now = Instant.now();
        if (contest.status(now) != Contest.ContestStatus.RUNNING) {
            throw new BadRequestException("The contest is not currently running");
        }
        if (!participantRepository.existsByContestIdAndUserId(contestId, userId)) {
            throw new ForbiddenException("You are not registered for this contest");
        }
        if (!contestProblemRepository.existsByContestIdAndProblemId(contestId, problemId)) {
            throw new BadRequestException("This problem is not part of the contest");
        }
    }

    /**
     * Records the outcome of a judged contest submission and refreshes the
     * participant's leaderboard entry. Idempotent for already-solved problems.
     */
    @Transactional
    public void recordAttempt(Long contestId, Long userId, Long problemId,
                              boolean accepted, Instant submissionTime, int submissionScore) {
        Contest contest = contestRepository.findById(contestId).orElse(null);
        if (contest == null) return;
        ContestProblem cp = contestProblemRepository
                .findByContestIdAndProblemId(contestId, problemId).orElse(null);
        if (cp == null) return;

        ContestProblemState state = stateRepository
                .findByContestIdAndUserIdAndProblemId(contestId, userId, problemId)
                .orElseGet(() -> ContestProblemState.builder()
                        .contestId(contestId).userId(userId).problemId(problemId).build());

        if (Boolean.TRUE.equals(state.getSolved())) {
            return; // Already solved; further submissions do not change the standing.
        }

        if (accepted) {
            state.setSolved(true);
            state.setSolvedAt(submissionTime);
            state.setScore(cp.getPoints());
        } else {
            state.setWrongAttempts(state.getWrongAttempts() + 1);
        }
        stateRepository.save(state);
        leaderboardService.recomputeForUser(contestId, userId, contest.getPenaltyMinutes());
    }
}
