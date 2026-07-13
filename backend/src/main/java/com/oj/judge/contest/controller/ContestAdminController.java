package com.oj.judge.contest.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.contest.dto.*;
import com.oj.judge.contest.service.ContestService;
import com.oj.judge.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/contests")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Contests", description = "Contest authoring (ADMIN)")
public class ContestAdminController {

    private final ContestService contestService;

    @Operation(summary = "Create a contest")
    @PostMapping
    public ResponseEntity<ApiResponse<ContestDetailResponse>> create(
            @Valid @RequestBody CreateContestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("Contest created", contestService.create(request, SecurityUtils.currentUserId())));
    }

    @Operation(summary = "Update a contest")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContestDetailResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateContestRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Contest updated", contestService.update(id, request)));
    }

    @Operation(summary = "Delete a contest")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        contestService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Contest deleted", null));
    }

    @Operation(summary = "Add a problem to a contest")
    @PostMapping("/{id}/problems")
    public ResponseEntity<ApiResponse<Void>> addProblem(
            @PathVariable Long id, @Valid @RequestBody AddContestProblemRequest request) {
        contestService.addProblem(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Problem added", null));
    }

    @Operation(summary = "Remove a problem from a contest")
    @DeleteMapping("/{id}/problems/{problemId}")
    public ResponseEntity<ApiResponse<Void>> removeProblem(
            @PathVariable Long id, @PathVariable Long problemId) {
        contestService.removeProblem(id, problemId);
        return ResponseEntity.ok(ApiResponse.ok("Problem removed", null));
    }
}
