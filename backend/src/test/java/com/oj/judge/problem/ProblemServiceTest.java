package com.oj.judge.problem;

import com.oj.judge.common.exception.ConflictException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.problem.dto.CreateProblemRequest;
import com.oj.judge.problem.dto.ProblemDetailResponse;
import com.oj.judge.problem.entity.Difficulty;
import com.oj.judge.problem.entity.Problem;
import com.oj.judge.problem.mapper.ProblemMapper;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.problem.repository.TagRepository;
import com.oj.judge.problem.service.ProblemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProblemServiceTest {

    @Mock ProblemRepository problemRepository;
    @Mock TagRepository tagRepository;

    ProblemService problemService;

    @BeforeEach
    void setUp() {
        problemService = new ProblemService(problemRepository, tagRepository, new ProblemMapper());
    }

    @Test
    void createGeneratesSlugAndPersists() {
        CreateProblemRequest req = new CreateProblemRequest(
                "Two Sum", null, "Find two numbers", null, null, null, null,
                "EASY", 1000, 128, null, null, true);
        when(problemRepository.existsBySlug("two-sum")).thenReturn(false);
        when(problemRepository.save(any(Problem.class))).thenAnswer(inv -> {
            Problem p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProblemDetailResponse res = problemService.create(req, 1L);

        assertThat(res.slug()).isEqualTo("two-sum");
        assertThat(res.difficulty()).isEqualTo("EASY");
        assertThat(res.timeLimitMs()).isEqualTo(1000);
    }

    @Test
    void createRejectsDuplicateSlug() {
        CreateProblemRequest req = new CreateProblemRequest(
                "Two Sum", "two-sum", "stmt", null, null, null, null,
                "EASY", null, null, null, null, true);
        when(problemRepository.existsBySlug("two-sum")).thenReturn(true);
        assertThatThrownBy(() -> problemService.create(req, 1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void getUnpublishedAsNonAdminIsNotFound() {
        Problem p = Problem.builder().id(5L).slug("hidden").title("Hidden").statement("s")
                .difficulty(Difficulty.HARD).published(false).timeLimitMs(1000).memoryLimitMb(256)
                .totalSubmissions(0).acceptedSubmissions(0).build();
        when(problemRepository.findBySlug("hidden")).thenReturn(Optional.of(p));
        assertThatThrownBy(() -> problemService.getBySlug("hidden", false))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
