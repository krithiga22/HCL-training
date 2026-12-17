package com.alumni.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssignRoleRequest(
        @Schema(example = "1", description = "ID of an active ADMIN user performing the role assignment")
        @NotNull(message = "Admin user ID is required")
        Long adminUserId,

        @Schema(example = "EVENT_REVIEWER", allowableValues = {"ADMIN", "ALUMNI", "STUDENT", "EVENT_REVIEWER"})
        @NotBlank(message = "Role name is required")
        String roleName
) {
}
