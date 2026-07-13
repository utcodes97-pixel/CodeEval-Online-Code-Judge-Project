package com.oj.judge.contest.service;

import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ConflictException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.common.util.SlugUtils;
import com.oj.judge.contest.dto.*;
import com.oj.judge.contest.entity.Contest;
import com.oj.judge.contest.entity.ContestParticipant;
import com.oj.judge.contest.entity.ContestProblem;
import com.oj.judge.contest.mapper.ContestMapper;
import com.oj.judge.contest.repository.*;
import com.oj.judge.problem.entity.Problem;
import com.oj.judge.problem.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContestService {

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestParticipantRepository participantRepository;
    private final ProblemRepository problemRepository;
    private final ContestMapper contestMapper;

    // ---------------- Public reads ----------------

    @Transactional(readOnly = true)
    public PagedResponse<ContestSummaryResponse> listPublished(int page, int size) {
        Page<Contest> contests = contestRepository
                .findByPublishedTrueOrderByStartTimeDesc(PageRequest.of(page, Math.min(size, 50)));
        List<ContestSummaryResponse> rows = contests.getContent().stream()
                .map(c -> contestMapper.toSummary(c,
                        participantRepository.countByContestId(c.getId()),
                        contestProblemRepository.countByContestId(c.getId())))
                .toList();
        return PagedResponse.from(contests, rows);
    }

    @Transactional(readOnly = true)
    public ContestDetailResponse getBySlug(String slug, Long userId, boolean isAdmin) {
        Contest contest = contestRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", slug));
        if (!contest.getPublished() && !isAdmin) {
            throw new ResourceNotFoundException("Contest", slug);
        }
        boolean registered = userId != null
                && participantRepository.existsByContestIdAndUserId(contest.getId(), userId);
        boolean hideProblems = contest.status(Instant.now()) == Contest.ContestStatus.UPCOMING && !isAdmin;
        List<ContestProblemResponse> problems = hideProblems ? List.of() : listContestProblems(contest.getId());
        return contestMapper.toDetail(contest,
                participantRepository.countByContestId(contest.getId()), registered, problems);
    }

    @Transactional(readOnly = true)
    public List<ContestProblemResponse> listContestProblems(Long contestId) {
        return contestProblemRepository.findByContestIdOrderByOrderingAsc(contestId).stream()
                .map(cp -> {
                    Problem p = problemRepository.findById(cp.getProblemId()).orElse(null);
                    return new ContestProblemResponse(
                            cp.getProblemId(),
                            p != null ? p.getSlug() : null,
                            p != null ? p.getTitle() : "(deleted)",
                            p != null ? p.getDifficulty().name() : "UNKNOWN",
                            cp.getLabel(), cp.getPoints(), cp.getOrdering());
                })
                .toList();
    }

    @Transactional
    public void register(Long contestId, Long userId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", contestId));
        if (!contest.getPublished()) {
            throw new BadRequestException("Contest is not open for registration");
        }
        if (contest.status(Instant.now()) == Contest.ContestStatus.FINISHED) {
            throw new BadRequestException("Contest has already finished");
        }
        if (participantRepository.existsByContestIdAndUserId(contestId, userId)) {
            throw new ConflictException("Already registered for this contest");
        }
        participantRepository.save(ContestParticipant.builder()
                .contestId(contestId).userId(userId).build());
    }

    // ---------------- Admin CRUD ----------------

    @Transactional
    public ContestDetailResponse create(CreateContestRequest request, Long adminId) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        String slug = (request.slug() == null || request.slug().isBlank())
                ? SlugUtils.slugify(request.title()) : SlugUtils.slugify(request.slug());
        if (contestRepository.existsBySlug(slug)) {
            throw new ConflictException("A contest with slug '" + slug + "' already exists");
        }
        Contest contest = Contest.builder()
                .slug(slug)
                .title(request.title())
                .description(request.description())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .penaltyMinutes(request.penaltyMinutes() != null ? request.penaltyMinutes() : 20)
                .published(Boolean.TRUE.equals(request.published()))
                .createdBy(adminId)
                .build();
        contest = contestRepository.save(contest);
        return contestMapper.toDetail(contest, 0, false, List.of());
    }

    @Transactional
    public ContestDetailResponse update(Long id, UpdateContestRequest request) {
        Contest contest = requireContest(id);
        if (request.title() != null) contest.setTitle(request.title());
        if (request.description() != null) contest.setDescription(request.description());
        if (request.startTime() != null) contest.setStartTime(request.startTime());
        if (request.endTime() != null) contest.setEndTime(request.endTime());
        if (request.penaltyMinutes() != null) contest.setPenaltyMinutes(request.penaltyMinutes());
        if (request.published() != null) contest.setPublished(request.published());
        if (!contest.getEndTime().isAfter(contest.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        contestRepository.save(contest);
        return contestMapper.toDetail(contest,
                participantRepository.countByContestId(id), false, listContestProblems(id));
    }

    @Transactional
    public void delete(Long id) {
        if (!contestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contest", id);
        }
        contestRepository.deleteById(id);
    }

    @Transactional
    public void addProblem(Long contestId, AddContestProblemRequest request) {
        requireContest(contestId);
        if (!problemRepository.existsById(request.problemId())) {
            throw new ResourceNotFoundException("Problem", request.problemId());
        }
        if (contestProblemRepository.existsByContestIdAndProblemId(contestId, request.problemId())) {
            throw new ConflictException("Problem already added to this contest");
        }
        if (contestProblemRepository.existsByContestIdAndLabel(contestId, request.label())) {
            throw new ConflictException("Label '" + request.label() + "' is already used in this contest");
        }
        int ordering = request.ordering() != null
                ? request.ordering() : (int) contestProblemRepository.countByContestId(contestId);
        contestProblemRepository.save(ContestProblem.builder()
                .contestId(contestId)
                .problemId(request.problemId())
                .label(request.label())
                .points(request.points() != null ? request.points() : 100)
                .ordering(ordering)
                .build());
    }

    @Transactional
    public void removeProblem(Long contestId, Long problemId) {
        requireContest(contestId);
        contestProblemRepository.deleteByContestIdAndProblemId(contestId, problemId);
    }

    private Contest requireContest(Long id) {
        return contestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contest", id));
    }
}
