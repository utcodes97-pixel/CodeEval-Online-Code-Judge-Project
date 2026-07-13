package com.oj.judge.submission.repository;

import com.oj.judge.submission.entity.Submission;
import com.oj.judge.submission.entity.Verdict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    Page<Submission> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Submission> findByUserIdAndProblemIdOrderByCreatedAtDesc(Long userId, Long problemId, Pageable pageable);

    Page<Submission> findByProblemIdOrderByCreatedAtDesc(Long problemId, Pageable pageable);

    Page<Submission> findByContestIdOrderByCreatedAtDesc(Long contestId, Pageable pageable);

    long countByVerdict(Verdict verdict);

    long countByUserId(Long userId);

    long countByUserIdAndVerdict(Long userId, Verdict verdict);

    boolean existsByUserIdAndProblemIdAndVerdict(Long userId, Long problemId, Verdict verdict);

    @Query("""
           SELECT s.verdict AS verdict, COUNT(s) AS cnt
           FROM Submission s WHERE s.userId = :userId GROUP BY s.verdict
           """)
    List<VerdictCount> countByVerdictForUser(@Param("userId") Long userId);

    @Query("""
           SELECT p.difficulty AS difficulty, COUNT(DISTINCT s.problemId) AS cnt
           FROM Submission s JOIN com.oj.judge.problem.entity.Problem p ON p.id = s.problemId
           WHERE s.userId = :userId AND s.verdict = com.oj.judge.submission.entity.Verdict.ACCEPTED
           GROUP BY p.difficulty
           """)
    List<DifficultyCount> countSolvedByDifficulty(@Param("userId") Long userId);

    @Query("""
           SELECT CAST(s.createdAt AS date) AS day, COUNT(s) AS cnt
           FROM Submission s
           WHERE s.userId = :userId AND s.createdAt >= :since
           GROUP BY CAST(s.createdAt AS date) ORDER BY day
           """)
    List<DailyCount> countDailySubmissions(@Param("userId") Long userId, @Param("since") Instant since);

    interface VerdictCount {
        Verdict getVerdict();
        long getCnt();
    }

    interface DifficultyCount {
        String getDifficulty();
        long getCnt();
    }

    interface DailyCount {
        java.sql.Date getDay();
        long getCnt();
    }
}
