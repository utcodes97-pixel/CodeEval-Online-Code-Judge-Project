package com.oj.judge.admin.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.problem.dto.*;
import com.oj.judge.problem.service.ProblemService;
import com.oj.judge.problem.service.TestCaseService;
import com.oj.judge.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/problems")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Problems", description = "Problem authoring and test-case management (ADMIN)")
public class ProblemAdminController {

    private final ProblemService problemService;
    private final TestCaseService testCaseService;

    @Operation(summary = "Create a new problem")
    @PostMapping
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> create(
            @Valid @RequestBody CreateProblemRequest request) {
        ProblemDetailResponse created = problemService.create(request, SecurityUtils.currentUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Problem created", created));
    }

    @Operation(summary = "Update an existing problem")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateProblemRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Problem updated", problemService.update(id, request)));
    }

    @Operation(summary = "Delete a problem and all its test cases")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        problemService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Problem deleted", null));
    }

    // -------- Test cases --------

    @Operation(summary = "List a problem's test cases")
    @GetMapping("/{id}/test-cases")
    public ResponseEntity<ApiResponse<List<TestCaseDto>>> listTestCases(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(testCaseService.list(id)));
    }

    @Operation(summary = "Add a single test case")
    @PostMapping("/{id}/test-cases")
    public ResponseEntity<ApiResponse<TestCaseDto>> addTestCase(
            @PathVariable Long id, @Valid @RequestBody TestCaseDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Test case added", testCaseService.add(id, dto)));
    }

    @Operation(summary = "Delete a test case")
    @DeleteMapping("/{id}/test-cases/{testCaseId}")
    public ResponseEntity<ApiResponse<Void>> deleteTestCase(
            @PathVariable Long id, @PathVariable Long testCaseId) {
        testCaseService.delete(id, testCaseId);
        return ResponseEntity.ok(ApiResponse.ok("Test case deleted", null));
    }

    @Operation(summary = "Bulk upload test cases from a text file "
            + "(cases separated by '---', input/output separated by '===')")
    @PostMapping(value = "/{id}/test-cases/upload", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> uploadTestCases(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean replaceExisting) {
        int count = testCaseService.bulkUpload(id, file, replaceExisting);
        return ResponseEntity.ok(ApiResponse.ok("Test cases uploaded", Map.of("imported", count)));
    }
}
