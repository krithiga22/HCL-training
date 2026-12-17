package com.alumni.job.dto;

import com.alumni.job.entity.ReferralRequest;
import com.alumni.job.entity.ReferralStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Alumni job referral request and approval status")
public record ReferralResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long requesterId,
        String requesterName,
        Long alumniId,
        String alumniName,
        String message,
        ReferralStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReferralResponse from(ReferralRequest referral) {
        return new ReferralResponse(
                referral.getId(),
                referral.getJob().getId(),
                referral.getJob().getTitle(),
                referral.getRequester().getId(),
                referral.getRequester().getFullName(),
                referral.getAlumni().getId(),
                referral.getAlumni().getFullName(),
                referral.getMessage(),
                referral.getStatus(),
                referral.getCreatedAt(),
                referral.getUpdatedAt()
        );
    }
}
