package com.oj.judge.problem.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.problem.dto.ProblemDetailResponse;
import com.oj.judge.problem.dto.ProblemSummaryResponse;
import com.oj.judge.problem.dto.TagResponse;
import com.oj.judge.problem.service.ProblemService;
import com.oj.judge.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
@Tag(name = "Problems", description = "Browse, search and read problems")
public class ProblemController {

    private final ProblemService problemService;

    @Operation(summary = "Search / list published problems with pagination and filters")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ProblemSummaryResponse>>> list(
            @Parameter(description = "Free-text query against the title") @RequestParam(required = false) String search,
            @Parameter(description = "EASY | MEDIUM | HARD") @RequestParam(required = false) String difficulty,
            @Parameter(description = "Tag slug") @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        boolean publishedOnly = !SecurityUtils.isAdmin();
        Page<ProblemSummaryResponse> result =
                problemService.search(search, difficulty, tag, publishedOnly,
                        PageRequest.of(page, Math.min(size, 100), sort));
        return ResponseEntity.ok(ApiResponse.ok(PagedResponse.from(result)));
    }

    @Operation(summary = "Get a problem's full detail by slug")
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> getBySlug(@PathVariable String slug) {
        ProblemDetailResponse detail = problemService.getBySlug(slug, SecurityUtils.isAdmin());
        return ResponseEntity.ok(ApiResponse.ok(detail));
    }

    @Operation(summary = "List all available tags")
    @GetMapping("/tags/all")
    public ResponseEntity<ApiResponse<List<TagResponse>>> tags() {
        return ResponseEntity.ok(ApiResponse.ok(problemService.listTags()));
    }
}
