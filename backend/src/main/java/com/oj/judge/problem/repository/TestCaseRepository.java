package com.oj.judge.problem.repository;

import com.oj.judge.problem.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblemIdOrderByOrderingAsc(Long problemId);
    long countByProblemId(Long problemId);
    void deleteByProblemId(Long problemId);
}
