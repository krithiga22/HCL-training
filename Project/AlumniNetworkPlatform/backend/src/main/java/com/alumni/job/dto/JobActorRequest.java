package com.alumni.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record JobActorRequest(
        @Schema(description = "Deprecated: identity is resolved from JWT SecurityContext", example = "1") Long actorUserId) {
}
