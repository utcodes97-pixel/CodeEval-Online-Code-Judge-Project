package com.oj.judge.admin.controller;

import com.oj.judge.admin.dto.PlatformStatsResponse;
import com.oj.judge.admin.service.AdminService;
import com.oj.judge.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Analytics", description = "Platform-wide analytics (ADMIN)")
public class AdminAnalyticsController {

    private final AdminService adminService;

    @Operation(summary = "Get platform-wide statistics")
    @GetMapping
    public ResponseEntity<ApiResponse<PlatformStatsResponse>> stats() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.platformStats()));
    }
}
