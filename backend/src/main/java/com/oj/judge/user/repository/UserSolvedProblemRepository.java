package com.oj.judge.user.repository;

import com.oj.judge.user.entity.UserSolvedProblem;
import com.oj.judge.user.entity.UserSolvedProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserSolvedProblemRepository extends JpaRepository<UserSolvedProblem, UserSolvedProblemId> {

    boolean existsById(UserSolvedProblemId id);

    long countByIdUserId(Long userId);

    @Query("SELECT s.id.problemId FROM UserSolvedProblem s WHERE s.id.userId = :userId")
    List<Long> findProblemIdsByUserId(@Param("userId") Long userId);
}
