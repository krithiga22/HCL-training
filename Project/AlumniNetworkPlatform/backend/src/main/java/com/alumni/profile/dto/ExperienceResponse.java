package com.alumni.profile.dto;

import com.alumni.profile.entity.Experience;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Work experience entry linked to a profile")
public record ExperienceResponse(
        Long id,
        Long profileId,
        String company,
        String title,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        boolean current,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
    public static ExperienceResponse from(Experience experience) {
        return new ExperienceResponse(
                experience.getId(),
                experience.getProfile().getId(),
                experience.getCompany(),
                experience.getTitle(),
                experience.getLocation(),
                experience.getStartDate(),
                experience.getEndDate(),
                experience.isCurrent(),
                experience.getDescription(),
                experience.getCreatedAt(),
                experience.getUpdatedAt()
        );
    }
}
