package com.oj.judge.problem.repository;

import com.oj.judge.problem.entity.Difficulty;
import com.oj.judge.problem.entity.Problem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProblemRepository extends JpaRepository<Problem, Long> {

    @EntityGraph(attributePaths = {"tags"})
    Optional<Problem> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByPublishedTrue();

    /**
     * Full search with optional filters. When a filter argument is null it is
     * ignored. Tag filtering is by slug; published-only is enforced for non-admins.
     */
    @Query("""
           SELECT DISTINCT p FROM Problem p
           LEFT JOIN p.tags t
           WHERE (:publishedOnly = false OR p.published = true)
             AND (:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')))
             AND (:difficulty IS NULL OR p.difficulty = :difficulty)
             AND (:tagSlug IS NULL OR t.slug = :tagSlug)
           """)
    Page<Problem> search(@Param("search") String search,
                         @Param("difficulty") Difficulty difficulty,
                         @Param("tagSlug") String tagSlug,
                         @Param("publishedOnly") boolean publishedOnly,
                         Pageable pageable);

    @org.springframework.data.jpa.repository.Modifying
    @Query("UPDATE Problem p SET p.totalSubmissions = p.totalSubmissions + 1 WHERE p.id = :id")
    void incrementTotalSubmissions(@Param("id") Long id);

    @org.springframework.data.jpa.repository.Modifying
    @Query("UPDATE Problem p SET p.acceptedSubmissions = p.acceptedSubmissions + 1 WHERE p.id = :id")
    void incrementAcceptedSubmissions(@Param("id") Long id);
}
