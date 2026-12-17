package com.alumni.mentorship.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateMentorRequest(
        @Schema(example = "1")
        @NotNull(message = "User ID is required")
        Long userId,

        @Schema(example = "Backend Systems, Java 21, Spring Boot")
        @NotBlank(message = "Expertise area is required")
        @Size(max = 200, message = "Expertise area must not exceed 200 characters")
        String expertiseArea,

        @Schema(example = "6")
        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Years of experience cannot be negative")
        Integer yearsOfExperience,

        @Schema(example = "5")
        @NotNull(message = "Maximum mentees is required")
        @Positive(message = "Maximum mentees must be greater than zero")
        Integer maxMentees,

        @Schema(example = "true")
        boolean available,

        @Schema(example = "Happy to guide students on system design, REST APIs, and technical interviews.")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio
) {
}
