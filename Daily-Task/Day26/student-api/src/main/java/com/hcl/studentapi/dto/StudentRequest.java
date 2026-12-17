package com.hcl.studentapi.dto;

import com.hcl.studentapi.validation.ValidDepartment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload for creating or updating a student")
public record StudentRequest(
        @Schema(
                description = "Full name of the student",
                example = "Ananya Sharma",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 2,
                maxLength = 100
        )
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Schema(
                description = "Unique student email address",
                example = "ananya.sharma@example.com",
                format = "email",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 5,
                maxLength = 150
        )
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @Schema(
                description = "Academic department code (validated case-insensitively and normalized to uppercase)",
                example = "CSE",
                requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"}
        )
        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 20, message = "Department must be between 2 and 20 characters")
        @ValidDepartment
        String department,

        @Schema(
                description = "Student age in years (must be positive)",
                example = "21",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minimum = "1"
        )
        @NotNull(message = "Age is required")
        @Positive(message = "Age must be a positive number")
        Integer age
) {
}
