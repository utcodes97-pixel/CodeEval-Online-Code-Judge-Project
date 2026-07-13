package com.oj.judge.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "user_solved_problems")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSolvedProblem {

    @EmbeddedId
    private UserSolvedProblemId id;

    @Column(name = "solved_at", nullable = false)
    private Instant solvedAt;

    @PrePersist
    void onCreate() {
        if (solvedAt == null) {
            solvedAt = Instant.now();
        }
    }
}
