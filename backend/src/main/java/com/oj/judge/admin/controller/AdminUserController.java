package com.oj.judge.admin.controller;

import com.oj.judge.admin.service.AdminService;
import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.user.dto.AdminUserResponse;
import com.oj.judge.user.dto.UpdateUserRoleRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Users", description = "User administration (ADMIN)")
public class AdminUserController {

    private final AdminService adminService;

    @Operation(summary = "List / search users")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AdminUserResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listUsers(search, page, size)));
    }

    @Operation(summary = "Change a user's role")
    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateRole(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Role updated", adminService.updateRole(id, request)));
    }

    @Operation(summary = "Enable or disable a user account")
    @PatchMapping("/{id}/enabled")
    public ResponseEntity<ApiResponse<AdminUserResponse>> setEnabled(
            @PathVariable Long id, @RequestParam boolean enabled) {
        return ResponseEntity.ok(ApiResponse.ok("Account updated", adminService.setEnabled(id, enabled)));
    }

    @Operation(summary = "Delete a (non-admin) user")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted", null));
    }
}
