package com.oj.judge.contest.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "contest_problems")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContestProblem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id", nullable = false)
    private Long contestId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(nullable = false, length = 5)
    private String label;

    @Column(nullable = false)
    @Builder.Default
    private Integer points = 100;

    @Column(nullable = false)
    @Builder.Default
    private Integer ordering = 0;
}
