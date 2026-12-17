package com.alumni.profile.dto;

import com.alumni.profile.entity.Education;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Academic education entry linked to a profile")
public record EducationResponse(
        Long id,
        Long profileId,
        String institution,
        String degree,
        String fieldOfStudy,
        Integer startYear,
        Integer endYear,
        Instant createdAt,
        Instant updatedAt
) {
    public static EducationResponse from(Education education) {
        return new EducationResponse(
                education.getId(),
                education.getProfile().getId(),
                education.getInstitution(),
                education.getDegree(),
                education.getFieldOfStudy(),
                education.getStartYear(),
                education.getEndYear(),
                education.getCreatedAt(),
                education.getUpdatedAt()
        );
    }
}
