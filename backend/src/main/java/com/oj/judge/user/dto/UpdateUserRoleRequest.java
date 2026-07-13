package com.oj.judge.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateUserRoleRequest(
        @NotNull @Pattern(regexp = "USER|ADMIN", message = "Role must be USER or ADMIN")
        String role) {
}
