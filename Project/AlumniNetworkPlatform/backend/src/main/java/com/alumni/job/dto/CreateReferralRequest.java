package com.alumni.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReferralRequest(
        @Schema(example = "3")
        @NotNull(message = "Requester user ID is required")
        Long requesterId,

        @Schema(example = "1")
        @NotNull(message = "Alumni user ID is required")
        Long alumniId,

        @Schema(example = "Hi! I graduated in 2024 and built two Spring Boot REST APIs. Could you refer me?")
        @Size(max = 1000, message = "Message must not exceed 1000 characters")
        String message
) {
}
