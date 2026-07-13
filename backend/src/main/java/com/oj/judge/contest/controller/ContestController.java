package com.oj.judge.contest.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.contest.dto.ContestDetailResponse;
import com.oj.judge.contest.dto.ContestSummaryResponse;
import com.oj.judge.contest.service.ContestService;
import com.oj.judge.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
@Tag(name = "Contests", description = "Browse, view and register for contests")
public class ContestController {

    private final ContestService contestService;

    @Operation(summary = "List published contests")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ContestSummaryResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(contestService.listPublished(page, size)));
    }

    @Operation(summary = "Get contest detail by slug")
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ContestDetailResponse>> get(@PathVariable String slug) {
        Long userId = isAuthenticated() ? SecurityUtils.currentUserId() : null;
        return ResponseEntity.ok(ApiResponse.ok(
                contestService.getBySlug(slug, userId, SecurityUtils.isAdmin())));
    }

    @Operation(summary = "Register the authenticated user for a contest",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/register")
    public ResponseEntity<ApiResponse<Void>> register(@PathVariable Long id) {
        contestService.register(id, SecurityUtils.currentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Registered for contest", null));
    }

    private boolean isAuthenticated() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && !(auth.getPrincipal() instanceof String s && s.equals("anonymousUser"));
    }
}
