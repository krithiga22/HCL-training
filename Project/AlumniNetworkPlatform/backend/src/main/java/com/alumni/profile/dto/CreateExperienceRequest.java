package com.alumni.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateExperienceRequest(
        @Schema(example = "HCLTech")
        @NotBlank(message = "Company is required")
        @Size(max = 150, message = "Company must not exceed 150 characters")
        String company,

        @Schema(example = "Software Engineer")
        @NotBlank(message = "Title is required")
        @Size(max = 120, message = "Title must not exceed 120 characters")
        String title,

        @Schema(example = "Chennai")
        @Size(max = 120, message = "Location must not exceed 120 characters")
        String location,

        @Schema(example = "2021-06-01")
        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @Schema(example = "2024-05-31")
        LocalDate endDate,

        @Schema(example = "false")
        boolean current,

        @Schema(example = "Built Spring Boot REST APIs and MySQL data pipelines.")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description
) {
}
