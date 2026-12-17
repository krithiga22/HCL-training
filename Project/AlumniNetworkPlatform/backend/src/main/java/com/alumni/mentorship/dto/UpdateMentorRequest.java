package com.alumni.mentorship.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateMentorRequest(
        @Schema(example = "Microservices, Cloud Architecture, Java 21")
        @NotBlank(message = "Expertise area is required")
        @Size(max = 200, message = "Expertise area must not exceed 200 characters")
        String expertiseArea,

        @Schema(example = "7")
        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Years of experience cannot be negative")
        Integer yearsOfExperience,

        @Schema(example = "8")
        @NotNull(message = "Maximum mentees is required")
        @Positive(message = "Maximum mentees must be greater than zero")
        Integer maxMentees,

        @Schema(example = "true")
        boolean available,

        @Schema(example = "Updated mentoring availability for final-year students.")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio
) {
}
