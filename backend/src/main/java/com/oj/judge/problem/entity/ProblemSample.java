package com.oj.judge.problem.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "problem_samples")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProblemSample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(nullable = false)
    @Builder.Default
    private Integer ordering = 0;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String input;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String output;

    @Column(columnDefinition = "TEXT")
    private String explanation;
}
