package com.oj.judge.leaderboard;

import com.oj.judge.contest.entity.ContestProblemState;
import com.oj.judge.contest.repository.ContestProblemStateRepository;
import com.oj.judge.leaderboard.entity.LeaderboardEntry;
import com.oj.judge.leaderboard.repository.LeaderboardEntryRepository;
import com.oj.judge.leaderboard.service.LeaderboardService;
import com.oj.judge.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceTest {

    @Mock LeaderboardEntryRepository leaderboardRepository;
    @Mock ContestProblemStateRepository stateRepository;
    @Mock UserRepository userRepository;

    @InjectMocks LeaderboardService leaderboardService;

    @Test
    void recomputeAggregatesSolvedScoreAndPenalty() {
        Instant now = Instant.now();
        ContestProblemState solved = ContestProblemState.builder()
                .contestId(1L).userId(2L).problemId(3L).solved(true).wrongAttempts(2)
                .solvedAt(now).score(100).build();
        ContestProblemState unsolved = ContestProblemState.builder()
                .contestId(1L).userId(2L).problemId(4L).solved(false).wrongAttempts(1)
                .score(0).build();
        when(stateRepository.findByContestIdAndUserId(1L, 2L)).thenReturn(List.of(solved, unsolved));
        when(leaderboardRepository.findByContestIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        leaderboardService.recomputeForUser(1L, 2L, 20);

        ArgumentCaptor<LeaderboardEntry> captor = ArgumentCaptor.forClass(LeaderboardEntry.class);
        org.mockito.Mockito.verify(leaderboardRepository).save(captor.capture());
        LeaderboardEntry saved = captor.getValue();
        assertThat(saved.getProblemsSolved()).isEqualTo(1);
        assertThat(saved.getTotalScore()).isEqualTo(100);
        assertThat(saved.getPenaltyMinutes()).isEqualTo(40); // 2 wrong * 20
        assertThat(saved.getLastAcceptedAt()).isEqualTo(now);
    }
}
