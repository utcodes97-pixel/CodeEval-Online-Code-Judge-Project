package com.oj.judge.contest.repository;

import com.oj.judge.contest.entity.ContestParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContestParticipantRepository extends JpaRepository<ContestParticipant, Long> {
    boolean existsByContestIdAndUserId(Long contestId, Long userId);
    Optional<ContestParticipant> findByContestIdAndUserId(Long contestId, Long userId);
    long countByContestId(Long contestId);
}
