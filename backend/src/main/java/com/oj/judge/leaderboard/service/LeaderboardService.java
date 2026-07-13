package com.oj.judge.leaderboard.service;

import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.contest.entity.ContestProblemState;
import com.oj.judge.contest.repository.ContestProblemStateRepository;
import com.oj.judge.leaderboard.dto.LeaderboardRowResponse;
import com.oj.judge.leaderboard.entity.LeaderboardEntry;
import com.oj.judge.leaderboard.repository.LeaderboardEntryRepository;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Maintains the denormalized per-contest leaderboard. It is recomputed for a
 * single participant whenever one of their submissions is judged, keeping the
 * read path (ranking query) fast.
 */
@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final LeaderboardEntryRepository leaderboardRepository;
    private final ContestProblemStateRepository stateRepository;
    private final UserRepository userRepository;

    @Transactional
    @CacheEvict(value = "leaderboard", key = "#contestId")
    public void recomputeForUser(Long contestId, Long userId, int penaltyMinutesPerWrong) {
        List<ContestProblemState> states = stateRepository.findByContestIdAndUserId(contestId, userId);

        int solved = 0;
        int score = 0;
        int penalty = 0;
        Instant lastAccepted = null;

        for (ContestProblemState st : states) {
            score += st.getScore();
            if (Boolean.TRUE.equals(st.getSolved())) {
                solved++;
                // ICPC-style penalty: minutes-from-start + wrong-attempt penalty.
                penalty += st.getWrongAttempts() * penaltyMinutesPerWrong;
                if (st.getSolvedAt() != null
                        && (lastAccepted == null || st.getSolvedAt().isAfter(lastAccepted))) {
                    lastAccepted = st.getSolvedAt();
                }
            }
        }

        LeaderboardEntry entry = leaderboardRepository
                .findByContestIdAndUserId(contestId, userId)
                .orElseGet(() -> LeaderboardEntry.builder()
                        .contestId(contestId).userId(userId).build());
        entry.setProblemsSolved(solved);
        entry.setTotalScore(score);
        entry.setPenaltyMinutes(penalty);
        entry.setLastAcceptedAt(lastAccepted);
        leaderboardRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public PagedResponse<LeaderboardRowResponse> getLeaderboard(Long contestId, int page, int size) {
        PageRequest pr = PageRequest.of(page, Math.min(size, 200));
        Page<LeaderboardEntry> entries = leaderboardRepository
                .findByContestIdOrderByTotalScoreDescPenaltyMinutesAscLastAcceptedAtAsc(contestId, pr);

        AtomicLong rank = new AtomicLong(pr.getOffset());
        List<LeaderboardRowResponse> rows = entries.getContent().stream()
                .map(e -> {
                    String username = userRepository.findById(e.getUserId())
                            .map(User::getUsername).orElse("unknown");
                    return new LeaderboardRowResponse(
                            rank.incrementAndGet(), e.getUserId(), username,
                            e.getProblemsSolved(), e.getTotalScore(),
                            e.getPenaltyMinutes(), e.getLastAcceptedAt());
                })
                .toList();
        return PagedResponse.from(entries, rows);
    }
}
