package com.alumni.profile.dto;

import com.alumni.profile.entity.PrivacySetting;
import com.alumni.profile.entity.Profile;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "User profile details with privacy-filtered contact fields")
public record ProfileResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String headline,
        String bio,
        String department,
        Integer graduationYear,
        String currentCompany,
        String designation,
        String location,
        String phone,
        String linkedinUrl,
        String githubUrl,
        PrivacySettingResponse privacySettings,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProfileResponse from(Profile profile, PrivacySetting privacy, boolean applyPrivacy) {
        String email = (!applyPrivacy || privacy == null || privacy.isShowEmail())
                ? profile.getUser().getEmail()
                : null;
        String phone = (!applyPrivacy || privacy == null || privacy.isShowPhone())
                ? profile.getPhone()
                : null;
        String company = (!applyPrivacy || privacy == null || privacy.isShowCompany())
                ? profile.getCurrentCompany()
                : null;
        String location = (!applyPrivacy || privacy == null || privacy.isShowLocation())
                ? profile.getLocation()
                : null;
        String linkedin = (!applyPrivacy || privacy == null || privacy.isShowLinkedin())
                ? profile.getLinkedinUrl()
                : null;

        return new ProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getFullName(),
                email,
                profile.getHeadline(),
                profile.getBio(),
                profile.getDepartment(),
                profile.getGraduationYear(),
                company,
                profile.getDesignation(),
                location,
                phone,
                linkedin,
                profile.getGithubUrl(),
                privacy != null ? PrivacySettingResponse.from(privacy) : null,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
