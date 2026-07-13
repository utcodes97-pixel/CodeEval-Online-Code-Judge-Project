package com.oj.judge.contest.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Per-participant, per-problem judging state used to compute score & penalty.
 */
@Entity
@Table(name = "contest_problem_states")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContestProblemState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id", nullable = false)
    private Long contestId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(nullable = false)
    @Builder.Default
    private Boolean solved = false;

    @Column(name = "wrong_attempts", nullable = false)
    @Builder.Default
    private Integer wrongAttempts = 0;

    @Column(name = "solved_at")
    private Instant solvedAt;

    @Column(nullable = false)
    @Builder.Default
    private Integer score = 0;
}
