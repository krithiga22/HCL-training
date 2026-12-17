package com.alumni.mentorship.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMentorshipRequest(
        @Schema(example = "1")
        @NotNull(message = "Mentor ID is required")
        Long mentorId,

        @Schema(example = "3")
        @NotNull(message = "Student user ID is required")
        Long studentId,

        @Schema(example = "Spring Boot Interview Preparation")
        @NotBlank(message = "Mentorship topic is required")
        @Size(max = 200, message = "Topic must not exceed 200 characters")
        String topic,

        @Schema(example = "I would appreciate guidance on structuring my backend capstone project.")
        @Size(max = 1000, message = "Message must not exceed 1000 characters")
        String message
) {
}
