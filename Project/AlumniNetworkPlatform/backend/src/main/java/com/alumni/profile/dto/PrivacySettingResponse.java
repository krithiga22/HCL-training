package com.alumni.profile.dto;

import com.alumni.profile.entity.PrivacySetting;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Visibility flags controlling public profile fields")
public record PrivacySettingResponse(
        Long id,
        Long profileId,
        boolean showEmail,
        boolean showPhone,
        boolean showCompany,
        boolean showLocation,
        boolean showLinkedin,
        Instant createdAt,
        Instant updatedAt
) {
    public static PrivacySettingResponse from(PrivacySetting setting) {
        return new PrivacySettingResponse(
                setting.getId(),
                setting.getProfile().getId(),
                setting.isShowEmail(),
                setting.isShowPhone(),
                setting.isShowCompany(),
                setting.isShowLocation(),
                setting.isShowLinkedin(),
                setting.getCreatedAt(),
                setting.getUpdatedAt()
        );
    }
}
