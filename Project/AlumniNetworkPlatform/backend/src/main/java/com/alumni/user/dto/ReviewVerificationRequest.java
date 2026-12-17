package com.alumni.user.dto;

import com.alumni.user.entity.VerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewVerificationRequest(
        @Schema(example = "1", description = "ID of an active ADMIN user reviewing this request")
        @NotNull(message = "Admin user ID is required")
        Long adminUserId,

        @Schema(example = "APPROVED", allowableValues = {"APPROVED", "REJECTED"})
        @NotNull(message = "Verification status is required")
        VerificationStatus status,

        @Schema(example = "Verified against official graduation records")
        @Size(max = 500, message = "Remarks must not exceed 500 characters")
        String remarks
) {
}
