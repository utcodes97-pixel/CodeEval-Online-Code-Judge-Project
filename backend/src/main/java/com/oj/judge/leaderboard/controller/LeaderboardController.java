package com.oj.judge.leaderboard.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.leaderboard.dto.LeaderboardRowResponse;
import com.oj.judge.leaderboard.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "Per-contest standings")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(summary = "Get the leaderboard for a contest")
    @GetMapping("/contest/{contestId}")
    public ResponseEntity<ApiResponse<PagedResponse<LeaderboardRowResponse>>> contestLeaderboard(
            @PathVariable Long contestId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaderboardService.getLeaderboard(contestId, page, size)));
    }
}
