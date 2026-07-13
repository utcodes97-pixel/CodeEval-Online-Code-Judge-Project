package com.oj.judge.language.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "languages")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "compile_cmd", length = 500)
    private String compileCmd;

    @Column(name = "run_cmd", nullable = false, length = 500)
    private String runCmd;

    @Column(name = "source_file", nullable = false, length = 100)
    private String sourceFile;

    @Column(name = "time_factor", nullable = false)
    @Builder.Default
    private BigDecimal timeFactor = BigDecimal.ONE;

    @Column(name = "memory_factor", nullable = false)
    @Builder.Default
    private BigDecimal memoryFactor = BigDecimal.ONE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
