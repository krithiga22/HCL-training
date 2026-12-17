package com.alumni.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitVerificationRequest(
        @Schema(example = "2020")
        @NotNull(message = "Graduation year is required")
        @Min(value = 1950, message = "Graduation year must be 1950 or later")
        @Max(value = 2100, message = "Graduation year must be 2100 or earlier")
        Integer graduationYear,

        @Schema(example = "Information Technology")
        @NotBlank(message = "Department is required")
        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @Schema(example = "IT2020-042")
        @Size(max = 50, message = "Roll number must not exceed 50 characters")
        String rollNumber
) {
}
