package com.oj.judge.contest.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "contests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Contest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(name = "penalty_minutes", nullable = false)
    @Builder.Default
    private Integer penaltyMinutes = 20;

    @Column(nullable = false)
    @Builder.Default
    private Boolean published = false;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public ContestStatus status(Instant now) {
        if (now.isBefore(startTime)) return ContestStatus.UPCOMING;
        if (now.isAfter(endTime)) return ContestStatus.FINISHED;
        return ContestStatus.RUNNING;
    }

    public enum ContestStatus {
        UPCOMING, RUNNING, FINISHED
    }
}
