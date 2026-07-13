package com.oj.judge.dashboard.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.dashboard.dto.DashboardResponse;
import com.oj.judge.dashboard.service.DashboardService;
import com.oj.judge.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard", description = "Aggregated statistics for the authenticated user")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Get the authenticated user's dashboard")
    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getDashboard(SecurityUtils.currentUserId())));
    }
}
