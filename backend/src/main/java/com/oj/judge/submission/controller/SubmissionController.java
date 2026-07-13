package com.oj.judge.submission.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.security.SecurityUtils;
import com.oj.judge.submission.dto.*;
import com.oj.judge.submission.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Submit solutions and inspect verdicts")
public class SubmissionController {

    private final SubmissionService submissionService;

    @Operation(summary = "Submit a solution for judging", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @Valid @RequestBody CreateSubmissionRequest request) {
        SubmissionResponse response = submissionService.submit(SecurityUtils.currentUserId(), request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Submission queued for judging", response));
    }

    @Operation(summary = "Poll a submission's current verdict/status")
    @GetMapping("/{id}/status")
    public ResponseEntity<ApiResponse<SubmissionResponse>> status(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.getStatus(id)));
    }

    @Operation(summary = "Get a submission's full detail (owner or admin only)",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubmissionDetailResponse>> detail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                submissionService.getDetail(id, SecurityUtils.currentUserId(), SecurityUtils.isAdmin())));
    }

    @Operation(summary = "List the authenticated user's submissions",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PagedResponse<SubmissionSummaryResponse>>> mySubmissions(
            @RequestParam(required = false) Long problemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                submissionService.listForUser(SecurityUtils.currentUserId(), problemId, page, size)));
    }

    @Operation(summary = "List all submissions for a given problem")
    @GetMapping("/problem/{problemId}")
    public ResponseEntity<ApiResponse<PagedResponse<SubmissionSummaryResponse>>> byProblem(
            @PathVariable Long problemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.listForProblem(problemId, page, size)));
    }
}
