package com.alumni.profile.service;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.common.exception.DuplicateResourceException;
import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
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
import com.alumni.profile.entity.Education;
import com.alumni.profile.entity.Experience;
import com.alumni.profile.entity.PrivacySetting;
import com.alumni.profile.entity.Profile;
import com.alumni.profile.entity.Skill;
import com.alumni.profile.repository.EducationRepository;
import com.alumni.profile.repository.ExperienceRepository;
import com.alumni.profile.repository.PrivacySettingRepository;
import com.alumni.profile.repository.ProfileRepository;
import com.alumni.profile.repository.SkillRepository;
import com.alumni.security.CurrentUserService;
import com.alumni.user.entity.User;
import com.alumni.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProfileServiceImpl implements ProfileService {

    private static final Logger log = LoggerFactory.getLogger(ProfileServiceImpl.class);
    private static final Set<String> PROFILE_SORT_FIELDS = Set.of("id", "department", "graduationYear",
            "currentCompany", "createdAt");

    private final ProfileRepository profileRepo;
    private final UserRepository userRepo;
    private final EducationRepository educationRepo;
    private final ExperienceRepository experienceRepo;
    private final SkillRepository skillRepo;
    private final PrivacySettingRepository privacyRepo;
    private final CurrentUserService currentUserService;

    public ProfileServiceImpl(ProfileRepository profileRepo, UserRepository userRepo, EducationRepository educationRepo,
            ExperienceRepository experienceRepo, SkillRepository skillRepo, PrivacySettingRepository privacyRepo,
            CurrentUserService currentUserService) {
        this.profileRepo = profileRepo;
        this.userRepo = userRepo;
        this.educationRepo = educationRepo;
        this.experienceRepo = experienceRepo;
        this.skillRepo = skillRepo;
        this.privacyRepo = privacyRepo;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public ProfileResponse createProfile(CreateProfileRequest req) {
        currentUserService.requireOwnerOrAdmin(req.userId(), "create a profile for another user");
        User owner = userRepo.findByIdAndIsDeletedFalse(req.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + req.userId()));

        if (profileRepo.existsByUserId(req.userId())) {
            throw new DuplicateResourceException("Profile already exists for user id: " + req.userId());
        }

        Profile profile = new Profile();
        profile.setUser(owner);
        populateProfile(profile, req.headline(), req.bio(), req.department(), req.graduationYear(),
                req.currentCompany(), req.designation(), req.location(), req.phone(), req.linkedinUrl(),
                req.githubUrl());

        Profile savedProfile = profileRepo.save(profile);

        PrivacySetting defaults = new PrivacySetting();
        defaults.setProfile(savedProfile);
        PrivacySetting savedPrivacy = privacyRepo.save(defaults);

        log.info("Created profile id={} for userId={}", savedProfile.getId(), owner.getId());
        return ProfileResponse.from(savedProfile, savedPrivacy, false);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfileById(Long profileId, boolean applyPrivacy) {
        Profile profile = requireActiveProfile(profileId);
        PrivacySetting privacy = privacyRepo.findByProfileId(profile.getId()).orElse(null);
        boolean effectivePrivacy = applyPrivacy && !currentUserService.isOwnerOrAdmin(profile.getUser().getId());
        return ProfileResponse.from(profile, privacy, effectivePrivacy);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long userId, boolean applyPrivacy) {
        userRepo.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
        Profile profile = profileRepo.findActiveByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user id: " + userId));
        PrivacySetting privacy = privacyRepo.findByProfileId(profile.getId()).orElse(null);
        boolean effectivePrivacy = applyPrivacy && !currentUserService.isOwnerOrAdmin(userId);
        return ProfileResponse.from(profile, privacy, effectivePrivacy);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProfileResponse> getActiveProfiles(String department, String company, Integer graduationYear,
            boolean applyPrivacy, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "id", PROFILE_SORT_FIELDS);
        Page<Profile> profilePage = profileRepo.searchActiveProfiles(TextUtils.trimToNull(department),
                TextUtils.trimToNull(company), graduationYear, pageable);
        if (profilePage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        List<Long> profileIds = profilePage.getContent().stream().map(Profile::getId).toList();
        Map<Long, PrivacySetting> privacyByProfileId = privacyRepo.findAllByProfileIdIn(profileIds).stream()
                .collect(Collectors.toMap(ps -> ps.getProfile().getId(), Function.identity()));

        Page<ProfileResponse> result = profilePage.map(profile -> {
            boolean effectivePrivacy = applyPrivacy && !currentUserService.isOwnerOrAdmin(profile.getUser().getId());
            return ProfileResponse.from(profile, privacyByProfileId.get(profile.getId()), effectivePrivacy);
        });
        return PageResponse.from(result);
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(Long profileId, UpdateProfileRequest req) {
        Profile profile = requireOwnedActiveProfile(profileId, "update this profile");
        populateProfile(profile, req.headline(), req.bio(), req.department(), req.graduationYear(),
                req.currentCompany(), req.designation(), req.location(), req.phone(), req.linkedinUrl(),
                req.githubUrl());
        Profile updated = profileRepo.save(profile);
        PrivacySetting privacy = privacyRepo.findByProfileId(updated.getId()).orElse(null);
        log.info("Updated profile id={}", updated.getId());
        return ProfileResponse.from(updated, privacy, false);
    }

    @Override
    @Transactional
    public void softDeleteProfile(Long profileId) {
        Profile profile = requireOwnedActiveProfile(profileId, "delete this profile");
        profile.softDelete();
        profileRepo.save(profile);
        log.info("Soft-deleted profile id={} (user account id={} preserved)", profileId, profile.getUser().getId());
    }

    @Override
    @Transactional
    public EducationResponse addEducation(Long profileId, CreateEducationRequest req) {
        Profile profile = requireOwnedActiveProfile(profileId, "modify education on this profile");
        if (req.startYear() != null && req.endYear() != null && req.endYear() < req.startYear()) {
            throw new BusinessRuleException("End year cannot be earlier than start year");
        }

        Education edu = new Education();
        edu.setProfile(profile);
        edu.setInstitution(req.institution().trim());
        edu.setDegree(req.degree().trim());
        edu.setFieldOfStudy(TextUtils.trimToNull(req.fieldOfStudy()));
        edu.setStartYear(req.startYear());
        edu.setEndYear(req.endYear());

        return EducationResponse.from(educationRepo.save(edu));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationResponse> getEducations(Long profileId) {
        requireActiveProfile(profileId);
        return educationRepo.findAllByProfileIdOrderByStartYearDesc(profileId).stream().map(EducationResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void removeEducation(Long profileId, Long educationId) {
        requireOwnedActiveProfile(profileId, "modify education on this profile");
        Education edu = educationRepo.findByIdAndProfileId(educationId, profileId).orElseThrow(
                () -> new ResourceNotFoundException("Education entry not found for profile id: " + profileId));
        educationRepo.delete(edu);
    }

    @Override
    @Transactional
    public ExperienceResponse addExperience(Long profileId, CreateExperienceRequest req) {
        Profile profile = requireOwnedActiveProfile(profileId, "modify experience on this profile");
        if (req.current() && req.endDate() != null) {
            throw new BusinessRuleException("End date must be empty when experience is marked as current");
        }
        if (req.endDate() != null && req.endDate().isBefore(req.startDate())) {
            throw new BusinessRuleException("End date cannot be earlier than start date");
        }

        Experience exp = new Experience();
        exp.setProfile(profile);
        exp.setCompany(req.company().trim());
        exp.setTitle(req.title().trim());
        exp.setLocation(TextUtils.trimToNull(req.location()));
        exp.setStartDate(req.startDate());
        exp.setEndDate(req.endDate());
        exp.setCurrent(req.current());
        exp.setDescription(TextUtils.trimToNull(req.description()));

        return ExperienceResponse.from(experienceRepo.save(exp));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceResponse> getExperiences(Long profileId) {
        requireActiveProfile(profileId);
        return experienceRepo.findAllByProfileIdOrderByStartDateDesc(profileId).stream().map(ExperienceResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void removeExperience(Long profileId, Long experienceId) {
        requireOwnedActiveProfile(profileId, "modify experience on this profile");
        Experience exp = experienceRepo.findByIdAndProfileId(experienceId, profileId).orElseThrow(
                () -> new ResourceNotFoundException("Experience entry not found for profile id: " + profileId));
        experienceRepo.delete(exp);
    }

    @Override
    @Transactional
    public SkillResponse addSkill(Long profileId, CreateSkillRequest req) {
        Profile profile = requireOwnedActiveProfile(profileId, "modify skills on this profile");
        String skillName = req.name().trim();
        if (skillRepo.existsByProfileIdAndNameIgnoreCase(profileId, skillName)) {
            throw new DuplicateResourceException("Skill '" + skillName + "' is already added to this profile");
        }

        Skill skill = new Skill();
        skill.setProfile(profile);
        skill.setName(skillName);
        skill.setProficiency(TextUtils.trimToNull(req.proficiency()));
        return SkillResponse.from(skillRepo.save(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponse> getSkills(Long profileId) {
        requireActiveProfile(profileId);
        return skillRepo.findAllByProfileIdOrderByNameAsc(profileId).stream().map(SkillResponse::from).toList();
    }

    @Override
    @Transactional
    public void removeSkill(Long profileId, Long skillId) {
        requireOwnedActiveProfile(profileId, "modify skills on this profile");
        Skill skill = skillRepo.findByIdAndProfileId(skillId, profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found for profile id: " + profileId));
        skillRepo.delete(skill);
    }

    @Override
    @Transactional(readOnly = true)
    public PrivacySettingResponse getPrivacySettings(Long profileId) {
        requireOwnedActiveProfile(profileId, "view privacy settings for this profile");
        PrivacySetting setting = privacyRepo.findByProfileId(profileId).orElseThrow(
                () -> new ResourceNotFoundException("Privacy settings not found for profile id: " + profileId));
        return PrivacySettingResponse.from(setting);
    }

    @Override
    @Transactional
    public PrivacySettingResponse updatePrivacySettings(Long profileId, UpdatePrivacyRequest req) {
        Profile profile = requireOwnedActiveProfile(profileId, "update privacy settings for this profile");
        PrivacySetting setting = privacyRepo.findByProfileId(profileId).orElseGet(() -> {
            PrivacySetting created = new PrivacySetting();
            created.setProfile(profile);
            return created;
        });

        setting.setShowEmail(req.showEmail());
        setting.setShowPhone(req.showPhone());
        setting.setShowCompany(req.showCompany());
        setting.setShowLocation(req.showLocation());
        setting.setShowLinkedin(req.showLinkedin());
        return PrivacySettingResponse.from(privacyRepo.save(setting));
    }

    private Profile requireActiveProfile(Long profileId) {
        return profileRepo.findActiveByIdWithUser(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with id: " + profileId));
    }

    private Profile requireOwnedActiveProfile(Long profileId, String actionDescription) {
        Profile profile = requireActiveProfile(profileId);
        currentUserService.requireOwnerOrAdmin(profile.getUser().getId(), actionDescription);
        return profile;
    }

    private void populateProfile(Profile profile, String headline, String bio, String department,
            Integer graduationYear, String currentCompany, String designation, String location, String phone,
            String linkedinUrl, String githubUrl) {
        profile.setHeadline(TextUtils.trimToNull(headline));
        profile.setBio(TextUtils.trimToNull(bio));
        profile.setDepartment(TextUtils.trimToNull(department));
        profile.setGraduationYear(graduationYear);
        profile.setCurrentCompany(TextUtils.trimToNull(currentCompany));
        profile.setDesignation(TextUtils.trimToNull(designation));
        profile.setLocation(TextUtils.trimToNull(location));
        profile.setPhone(TextUtils.trimToNull(phone));
        profile.setLinkedinUrl(TextUtils.trimToNull(linkedinUrl));
        profile.setGithubUrl(TextUtils.trimToNull(githubUrl));
    }
}
