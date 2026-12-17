package com.alumni.profile.service;

import com.alumni.common.response.PageResponse;
import com.alumni.profile.dto.CreateEducationRequest;
import com.alumni.profile.dto.CreateExperienceRequest;
import com.alumni.profile.dto.CreateProfileRequest;
import com.alumni.profile.dto.CreateSkillRequest;
import com.alumni.profile.dto.EducationResponse;
import com.alumni.profile.dto.ExperienceResponse;
import com.alumni.profile.dto.PrivacySettingResponse;
import com.alumni.profile.dto.ProfileResponse;
import com.alumni.profile.dto.SkillResponse;
import com.alumni.profile.dto.UpdatePrivacyRequest;
import com.alumni.profile.dto.UpdateProfileRequest;

import java.util.List;

public interface ProfileService {

    ProfileResponse createProfile(CreateProfileRequest request);

    ProfileResponse getProfileById(Long profileId, boolean applyPrivacy);

    ProfileResponse getProfileByUserId(Long userId, boolean applyPrivacy);

    PageResponse<ProfileResponse> getActiveProfiles(
            String department,
            String company,
            Integer graduationYear,
            boolean applyPrivacy,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    ProfileResponse updateProfile(Long profileId, UpdateProfileRequest request);

    void softDeleteProfile(Long profileId);

    EducationResponse addEducation(Long profileId, CreateEducationRequest request);

    List<EducationResponse> getEducations(Long profileId);

    void removeEducation(Long profileId, Long educationId);

    ExperienceResponse addExperience(Long profileId, CreateExperienceRequest request);

    List<ExperienceResponse> getExperiences(Long profileId);

    void removeExperience(Long profileId, Long experienceId);

    SkillResponse addSkill(Long profileId, CreateSkillRequest request);

    List<SkillResponse> getSkills(Long profileId);

    void removeSkill(Long profileId, Long skillId);

    PrivacySettingResponse getPrivacySettings(Long profileId);

    PrivacySettingResponse updatePrivacySettings(Long profileId, UpdatePrivacyRequest request);
}
