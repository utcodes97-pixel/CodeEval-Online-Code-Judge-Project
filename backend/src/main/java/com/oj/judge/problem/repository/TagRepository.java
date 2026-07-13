package com.oj.judge.problem.repository;

import com.oj.judge.problem.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findBySlug(String slug);
    List<Tag> findBySlugIn(Set<String> slugs);
    boolean existsByName(String name);
}
