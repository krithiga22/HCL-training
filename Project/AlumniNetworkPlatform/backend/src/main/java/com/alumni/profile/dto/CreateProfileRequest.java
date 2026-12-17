package com.alumni.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProfileRequest(
        @Schema(example = "1")
        @NotNull(message = "User ID is required")
        Long userId,

        @Schema(example = "Senior Backend Engineer | Java & Spring Boot")
        @Size(max = 200, message = "Headline must not exceed 200 characters")
        String headline,

        @Schema(example = "B.Tech IT alumnus passionate about mentoring students in backend systems.")
        @Size(max = 2000, message = "Bio must not exceed 2000 characters")
        String bio,

        @Schema(example = "IT")
        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @Schema(example = "2020")
        @Min(value = 1950, message = "Graduation year must be 1950 or later")
        @Max(value = 2100, message = "Graduation year must be 2100 or earlier")
        Integer graduationYear,

        @Schema(example = "HCLTech")
        @Size(max = 150, message = "Company must not exceed 150 characters")
        String currentCompany,

        @Schema(example = "Senior Software Engineer")
        @Size(max = 120, message = "Designation must not exceed 120 characters")
        String designation,

        @Schema(example = "Chennai")
        @Size(max = 120, message = "Location must not exceed 120 characters")
        String location,

        @Schema(example = "+91-9876543210")
        @Size(max = 30, message = "Phone must not exceed 30 characters")
        String phone,

        @Schema(example = "https://linkedin.com/in/priya-nair")
        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        @Pattern(regexp = "^$|^https?://.+", message = "LinkedIn URL must start with http:// or https://")
        String linkedinUrl,

        @Schema(example = "https://github.com/priya-nair")
        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        @Pattern(regexp = "^$|^https?://.+", message = "GitHub URL must start with http:// or https://")
        String githubUrl
) {
}
