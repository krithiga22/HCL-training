package com.hcl.day28.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank(message = "Course code is required")
        @Size(min = 2, max = 20, message = "Course code must be between 2 and 20 characters")
        String code,

        @NotBlank(message = "Course title is required")
        @Size(min = 2, max = 120, message = "Course title must be between 2 and 120 characters")
        String title,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits cannot exceed 10")
        Integer credits
) {
}
