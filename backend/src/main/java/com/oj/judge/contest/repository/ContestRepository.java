package com.oj.judge.contest.repository;

import com.oj.judge.contest.entity.Contest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContestRepository extends JpaRepository<Contest, Long> {
    Optional<Contest> findBySlug(String slug);
    boolean existsBySlug(String slug);
    Page<Contest> findByPublishedTrueOrderByStartTimeDesc(Pageable pageable);
}
