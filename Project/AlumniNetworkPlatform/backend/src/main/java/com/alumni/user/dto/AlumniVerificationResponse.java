package com.alumni.user.dto;

import com.alumni.user.entity.AlumniVerification;
import com.alumni.user.entity.VerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Alumni verification request and review outcome")
public record AlumniVerificationResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "2") Long userId,
        @Schema(example = "Priya Nair") String userFullName,
        @Schema(example = "priya.nair@alumni.edu") String userEmail,
        @Schema(example = "2020") Integer graduationYear,
        @Schema(example = "Information Technology") String department,
        @Schema(example = "IT2020-042") String rollNumber,
        @Schema(example = "PENDING") VerificationStatus status,
        @Schema(example = "1") Long reviewedByUserId,
        @Schema(example = "Verified against official graduation records.") String remarks,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static AlumniVerificationResponse from(AlumniVerification verification) {
        Long reviewerId = verification.getReviewedBy() != null
                ? verification.getReviewedBy().getId()
                : null;
        return new AlumniVerificationResponse(
                verification.getId(),
                verification.getUser().getId(),
                verification.getUser().getFullName(),
                verification.getUser().getEmail(),
                verification.getGraduationYear(),
                verification.getDepartment(),
                verification.getRollNumber(),
                verification.getStatus(),
                reviewerId,
                verification.getRemarks(),
                verification.getReviewedAt(),
                verification.getCreatedAt(),
                verification.getUpdatedAt()
        );
    }
}
