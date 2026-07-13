package com.oj.judge.problem.service;

import com.oj.judge.common.exception.ConflictException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.common.util.SlugUtils;
import com.oj.judge.problem.dto.*;
import com.oj.judge.problem.entity.Difficulty;
import com.oj.judge.problem.entity.Problem;
import com.oj.judge.problem.entity.ProblemSample;
import com.oj.judge.problem.entity.Tag;
import com.oj.judge.problem.mapper.ProblemMapper;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.problem.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final TagRepository tagRepository;
    private final ProblemMapper problemMapper;

    // ---------------- Read (public) ----------------

    @Transactional(readOnly = true)
    public Page<ProblemSummaryResponse> search(String query, String difficulty, String tag,
                                               boolean publishedOnly, Pageable pageable) {
        Difficulty diff = difficulty == null || difficulty.isBlank()
                ? null : Difficulty.valueOf(difficulty.toUpperCase());
        String q = (query == null || query.isBlank()) ? null : query.trim();
        String tagSlug = (tag == null || tag.isBlank()) ? null : tag.trim();
        return problemRepository.search(q, diff, tagSlug, publishedOnly, pageable)
                .map(problemMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getBySlug(String slug, boolean allowUnpublished) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", slug));
        if (!problem.getPublished() && !allowUnpublished) {
            throw new ResourceNotFoundException("Problem", slug);
        }
        return problemMapper.toDetail(problem);
    }

    @Transactional(readOnly = true)
    public Problem requireById(Long id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", id));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> listTags() {
        return tagRepository.findAll().stream().map(problemMapper::toTagResponse).toList();
    }

    // ---------------- Admin CRUD ----------------

    @Transactional
    public ProblemDetailResponse create(CreateProblemRequest request, Long authorId) {
        String slug = (request.slug() == null || request.slug().isBlank())
                ? SlugUtils.slugify(request.title()) : SlugUtils.slugify(request.slug());
        if (problemRepository.existsBySlug(slug)) {
            throw new ConflictException("A problem with slug '" + slug + "' already exists");
        }
        Problem problem = Problem.builder()
                .slug(slug)
                .title(request.title())
                .statement(request.statement())
                .inputFormat(request.inputFormat())
                .outputFormat(request.outputFormat())
                .constraints(request.constraints())
                .explanation(request.explanation())
                .difficulty(Difficulty.valueOf(request.difficulty()))
                .timeLimitMs(request.timeLimitMs() != null ? request.timeLimitMs() : 2000)
                .memoryLimitMb(request.memoryLimitMb() != null ? request.memoryLimitMb() : 256)
                .published(Boolean.TRUE.equals(request.published()))
                .authorId(authorId)
                .tags(resolveTags(request.tags()))
                .build();
        applySamples(problem, request.samples());
        problem = problemRepository.save(problem);
        return problemMapper.toDetail(problem);
    }

    @Transactional
    public ProblemDetailResponse update(Long id, UpdateProblemRequest request) {
        Problem problem = requireById(id);
        if (request.title() != null) problem.setTitle(request.title());
        if (request.statement() != null) problem.setStatement(request.statement());
        if (request.inputFormat() != null) problem.setInputFormat(request.inputFormat());
        if (request.outputFormat() != null) problem.setOutputFormat(request.outputFormat());
        if (request.constraints() != null) problem.setConstraints(request.constraints());
        if (request.explanation() != null) problem.setExplanation(request.explanation());
        if (request.difficulty() != null) problem.setDifficulty(Difficulty.valueOf(request.difficulty()));
        if (request.timeLimitMs() != null) problem.setTimeLimitMs(request.timeLimitMs());
        if (request.memoryLimitMb() != null) problem.setMemoryLimitMb(request.memoryLimitMb());
        if (request.published() != null) problem.setPublished(request.published());
        if (request.tags() != null) problem.setTags(resolveTags(request.tags()));
        if (request.samples() != null) {
            problem.getSamples().clear();
            applySamples(problem, request.samples());
        }
        problemRepository.save(problem);
        return problemMapper.toDetail(problem);
    }

    @Transactional
    public void delete(Long id) {
        if (!problemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Problem", id);
        }
        problemRepository.deleteById(id);
    }

    // ---------------- Helpers ----------------

    private Set<Tag> resolveTags(Set<String> tagNames) {
        Set<Tag> resolved = new HashSet<>();
        if (tagNames == null) return resolved;
        for (String name : tagNames) {
            if (name == null || name.isBlank()) continue;
            String slug = SlugUtils.slugify(name);
            Tag tag = tagRepository.findBySlug(slug)
                    .orElseGet(() -> tagRepository.save(
                            Tag.builder().name(name.trim()).slug(slug).build()));
            resolved.add(tag);
        }
        return resolved;
    }

    private void applySamples(Problem problem, List<SampleDto> samples) {
        if (samples == null) return;
        AtomicInteger order = new AtomicInteger(0);
        for (SampleDto s : samples) {
            ProblemSample sample = ProblemSample.builder()
                    .problem(problem)
                    .ordering(s.ordering() != null ? s.ordering() : order.getAndIncrement())
                    .input(s.input())
                    .output(s.output())
                    .explanation(s.explanation())
                    .build();
            problem.getSamples().add(sample);
        }
    }
}
