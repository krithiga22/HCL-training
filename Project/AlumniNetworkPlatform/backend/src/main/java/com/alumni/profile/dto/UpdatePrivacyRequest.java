package com.alumni.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdatePrivacyRequest(
        @Schema(example = "false") boolean showEmail,
        @Schema(example = "false") boolean showPhone,
        @Schema(example = "true") boolean showCompany,
        @Schema(example = "true") boolean showLocation,
        @Schema(example = "true") boolean showLinkedin
) {
}
