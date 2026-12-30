package com.alumni.job.dto;

import com.alumni.job.entity.ReferralStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateReferralStatusRequest(
        @Schema(example = "APPROVED") @NotNull(message = "Referral status is required") ReferralStatus status) {
}
