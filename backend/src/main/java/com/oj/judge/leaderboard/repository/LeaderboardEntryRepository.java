package com.oj.judge.leaderboard.repository;

import com.oj.judge.leaderboard.entity.LeaderboardEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaderboardEntryRepository extends JpaRepository<LeaderboardEntry, Long> {

    Optional<LeaderboardEntry> findByContestIdAndUserId(Long contestId, Long userId);

    Page<LeaderboardEntry> findByContestIdOrderByTotalScoreDescPenaltyMinutesAscLastAcceptedAtAsc(
            Long contestId, Pageable pageable);
}
