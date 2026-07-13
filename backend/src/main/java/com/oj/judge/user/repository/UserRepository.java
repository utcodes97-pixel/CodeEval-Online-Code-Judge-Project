package com.oj.judge.user.repository;

import com.oj.judge.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    org.springframework.data.domain.Page<User> findByUsernameContainingIgnoreCase(String username, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT u FROM User u ORDER BY u.rating DESC")
    List<User> findTopByRating(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT COUNT(u) + 1 FROM User u WHERE u.rating > :rating")
    long computeRatingRank(@Param("rating") int rating);
}
