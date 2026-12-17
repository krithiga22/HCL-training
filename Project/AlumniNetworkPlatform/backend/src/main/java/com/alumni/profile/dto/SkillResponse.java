package com.alumni.profile.dto;

import com.alumni.profile.entity.Skill;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Skill entry linked to a profile")
public record SkillResponse(
        Long id,
        Long profileId,
        String name,
        String proficiency,
        Instant createdAt,
        Instant updatedAt
) {
    public static SkillResponse from(Skill skill) {
        return new SkillResponse(
                skill.getId(),
                skill.getProfile().getId(),
                skill.getName(),
                skill.getProficiency(),
                skill.getCreatedAt(),
                skill.getUpdatedAt()
        );
    }
}
