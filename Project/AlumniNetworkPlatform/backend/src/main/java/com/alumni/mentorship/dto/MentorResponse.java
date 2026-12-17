package com.alumni.mentorship.dto;

import com.alumni.mentorship.entity.Mentor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Alumni mentor profile with active mentee count and remaining capacity")
public record MentorResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String expertiseArea,
        Integer yearsOfExperience,
        Integer maxMentees,
        long activeMenteeCount,
        long remainingCapacity,
        boolean available,
        String bio,
        Instant createdAt,
        Instant updatedAt
) {
    public static MentorResponse from(Mentor mentor, long activeMenteeCount) {
        long remaining = Math.max(0L, mentor.getMaxMentees() - activeMenteeCount);
        return new MentorResponse(
                mentor.getId(),
                mentor.getUser().getId(),
                mentor.getUser().getFullName(),
                mentor.getUser().getEmail(),
                mentor.getExpertiseArea(),
                mentor.getYearsOfExperience(),
                mentor.getMaxMentees(),
                activeMenteeCount,
                remaining,
                mentor.isAvailable(),
                mentor.getBio(),
                mentor.getCreatedAt(),
                mentor.getUpdatedAt()
        );
    }
}
