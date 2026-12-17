package com.alumni.job.dto;

import com.alumni.job.entity.EmploymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateJobRequest(
        @Schema(example = "1")
        @NotNull(message = "Poster user ID is required")
        Long postedByUserId,

        @Schema(example = "Java Backend Developer")
        @NotBlank(message = "Job title is required")
        @Size(max = 180, message = "Title must not exceed 180 characters")
        String title,

        @Schema(example = "HCLTech")
        @NotBlank(message = "Company is required")
        @Size(max = 150, message = "Company must not exceed 150 characters")
        String company,

        @Schema(example = "Chennai")
        @NotBlank(message = "Location is required")
        @Size(max = 150, message = "Location must not exceed 150 characters")
        String location,

        @Schema(example = "Looking for a Java 21 + Spring Boot engineer with strong SQL fundamentals.")
        @NotBlank(message = "Description is required")
        @Size(max = 5000, message = "Description must not exceed 5000 characters")
        String description,

        @Schema(example = "800000.00")
        @DecimalMin(value = "0.00", message = "Minimum salary cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Minimum salary must have at most 10 integer digits and 2 decimal places")
        BigDecimal minSalary,

        @Schema(example = "1400000.00")
        @DecimalMin(value = "0.00", message = "Maximum salary cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Maximum salary must have at most 10 integer digits and 2 decimal places")
        BigDecimal maxSalary,

        @Schema(example = "true")
        boolean referralAvailable,

        @Schema(example = "2027-06-30")
        LocalDate expiresAt,

        @Schema(example = "FULL_TIME")
        EmploymentType employmentType
) {
}
