package com.alumni.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSkillRequest(
        @Schema(example = "Spring Boot")
        @NotBlank(message = "Skill name is required")
        @Size(max = 80, message = "Skill name must not exceed 80 characters")
        String name,

        @Schema(example = "ADVANCED")
        @Size(max = 30, message = "Proficiency must not exceed 30 characters")
        String proficiency
) {
}
