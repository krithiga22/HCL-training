package com.alumni.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EventRsvpRequest(
        @Schema(example = "3")
        @NotNull(message = "User ID is required")
        Long userId
) {
}
