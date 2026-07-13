package com.oj.judge.contest;

import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.contest.entity.Contest;
import com.oj.judge.contest.entity.ContestProblem;
import com.oj.judge.contest.entity.ContestProblemState;
import com.oj.judge.contest.repository.*;
import com.oj.judge.contest.service.ContestJudgingService;
import com.oj.judge.leaderboard.service.LeaderboardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestJudgingServiceTest {

    @Mock ContestRepository contestRepository;
    @Mock ContestProblemRepository contestProblemRepository;
    @Mock ContestParticipantRepository participantRepository;
    @Mock ContestProblemStateRepository stateRepository;
    @Mock LeaderboardService leaderboardService;

    @InjectMocks ContestJudgingService service;

    @Test
    void assertCanSubmitRejectsFinishedContest() {
        Contest contest = Contest.builder().id(1L)
                .startTime(Instant.now().minus(2, ChronoUnit.DAYS))
                .endTime(Instant.now().minus(1, ChronoUnit.DAYS))
                .penaltyMinutes(20).published(true).build();
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));

        assertThatThrownBy(() -> service.assertCanSubmit(1L, 2L, 3L))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void recordAcceptedAttemptMarksSolvedAndRecomputes() {
        Contest contest = Contest.builder().id(1L).penaltyMinutes(20)
                .startTime(Instant.now().minusSeconds(60)).endTime(Instant.now().plusSeconds(3600)).build();
        when(contestRepository.findById(1L)).thenReturn(Optional.of(contest));
        when(contestProblemRepository.findByContestIdAndProblemId(1L, 3L))
                .thenReturn(Optional.of(ContestProblem.builder().contestId(1L).problemId(3L).label("A").points(100).build()));
        when(stateRepository.findByContestIdAndUserIdAndProblemId(1L, 2L, 3L))
                .thenReturn(Optional.of(ContestProblemState.builder()
                        .contestId(1L).userId(2L).problemId(3L).solved(false).wrongAttempts(0).score(0).build()));

        service.recordAttempt(1L, 2L, 3L, true, Instant.now(), 100);

        verify(stateRepository).save(argThat(st -> Boolean.TRUE.equals(st.getSolved()) && st.getScore() == 100));
        verify(leaderboardService).recomputeForUser(1L, 2L, 20);
    }
}
