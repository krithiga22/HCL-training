package com.alumni.event.dto;

import com.alumni.event.entity.ReviewDecision;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitEventReviewRequest(
        @Schema(example = "APPROVED") @NotNull(message = "Review decision is required") ReviewDecision decision,

        @Schema(example = "Event agenda and venue details verified.") @Size(max = 1000, message = "Comments must not exceed 1000 characters") String comments) {
}
