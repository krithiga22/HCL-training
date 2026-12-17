package com.alumni.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EventActorRequest(
        @Schema(example = "1")
        @NotNull(message = "Actor user ID is required")
        Long actorUserId
) {
}
