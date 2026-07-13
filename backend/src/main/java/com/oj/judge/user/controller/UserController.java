package com.oj.judge.user.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.security.SecurityUtils;
import com.oj.judge.user.dto.*;
import com.oj.judge.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Profiles, statistics and account settings")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get the authenticated user's profile", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> me() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getOwnProfile(SecurityUtils.currentUserId())));
    }

    @Operation(summary = "Update the authenticated user's profile", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated",
                userService.updateProfile(SecurityUtils.currentUserId(), request)));
    }

    @Operation(summary = "Change the authenticated user's password", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/me/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(SecurityUtils.currentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed", null));
    }

    @Operation(summary = "Get the authenticated user's aggregate statistics",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me/stats")
    public ResponseEntity<ApiResponse<UserStatsResponse>> myStats() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getStats(SecurityUtils.currentUserId())));
    }

    @Operation(summary = "Get a user's public profile by username")
    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<PublicUserResponse>> publicProfile(@PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getPublicProfile(username)));
    }
}
