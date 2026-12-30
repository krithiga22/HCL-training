package com.alumni.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AssignRoleRequest(@Schema(example = "EVENT_REVIEWER", allowableValues = {
        "ADMIN", "ALUMNI", "STUDENT", "EVENT_REVIEWER" }) @NotBlank(message = "Role name is required") String roleName){
}
