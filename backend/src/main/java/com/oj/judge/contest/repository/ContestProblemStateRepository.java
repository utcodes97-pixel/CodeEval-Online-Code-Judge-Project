package com.oj.judge.contest.repository;

import com.oj.judge.contest.entity.ContestProblemState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContestProblemStateRepository extends JpaRepository<ContestProblemState, Long> {
    Optional<ContestProblemState> findByContestIdAndUserIdAndProblemId(Long contestId, Long userId, Long problemId);
    List<ContestProblemState> findByContestIdAndUserId(Long contestId, Long userId);
}
