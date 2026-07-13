package com.oj.judge.contest.repository;

import com.oj.judge.contest.entity.ContestProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContestProblemRepository extends JpaRepository<ContestProblem, Long> {
    List<ContestProblem> findByContestIdOrderByOrderingAsc(Long contestId);
    Optional<ContestProblem> findByContestIdAndProblemId(Long contestId, Long problemId);
    boolean existsByContestIdAndProblemId(Long contestId, Long problemId);
    boolean existsByContestIdAndLabel(Long contestId, String label);
    long countByContestId(Long contestId);
    void deleteByContestIdAndProblemId(Long contestId, Long problemId);
}
