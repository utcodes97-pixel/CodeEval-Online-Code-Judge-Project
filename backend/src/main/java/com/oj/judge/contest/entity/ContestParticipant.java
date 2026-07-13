package com.oj.judge.contest.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "contest_participants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContestParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id", nullable = false)
    private Long contestId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    @PrePersist
    void onCreate() {
        this.registeredAt = Instant.now();
    }
}
