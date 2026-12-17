package com.alumni.profile.controller;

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
import com.alumni.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/profiles")
@Tag(name = "Profile Management", description = "Alumni and student profile directory, education, experience, skills, and privacy settings")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @Operation(summary = "Create a profile", description = "Creates a profile and default privacy_settings row in a single transaction.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Profile created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Profile already exists for user", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProfileResponse> createProfile(@Valid @RequestBody CreateProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.createProfile(request));
    }

    @GetMapping
    @Operation(summary = "Search active profiles", description = "Filters by department, company, and graduationYear with pagination, sorting, and privacy masking.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profiles page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<ProfileResponse>> getActiveProfiles(
            @Parameter(description = "Department filter", example = "IT") @RequestParam(required = false) String department,
            @Parameter(description = "Company substring filter", example = "HCL") @RequestParam(required = false) String company,
            @Parameter(description = "Graduation year filter", example = "2020") @RequestParam(required = false) Integer graduationYear,
            @Parameter(description = "Apply privacy masking flags", example = "true") @RequestParam(defaultValue = "true") boolean applyPrivacy,
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, department, graduationYear, currentCompany, createdAt)", example = "id") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (ASC or DESC)", example = "ASC") @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(
                profileService.getActiveProfiles(
                        department, company, graduationYear, applyPrivacy, page, size, sortBy, sortDir
                )
        );
    }

    @GetMapping("/{profileId}")
    @Operation(summary = "Get an active profile by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "400", description = "Invalid profile ID", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProfileResponse> getProfileById(
            @Parameter(description = "Profile ID", example = "1") @PathVariable @Positive Long profileId,
            @RequestParam(defaultValue = "true") boolean applyPrivacy) {
        return ResponseEntity.ok(profileService.getProfileById(profileId, applyPrivacy));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get an active profile by user ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "Active user or profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProfileResponse> getProfileByUserId(
            @Parameter(description = "User ID", example = "1") @PathVariable @Positive Long userId,
            @RequestParam(defaultValue = "true") boolean applyPrivacy) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId, applyPrivacy));
    }

    @PutMapping("/{profileId}")
    @Operation(summary = "Update an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ProfileResponse> updateProfile(
            @PathVariable @Positive Long profileId,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(profileId, request));
    }

    @DeleteMapping("/{profileId}")
    @Operation(summary = "Soft delete a profile", description = "Sets is_deleted=true on the profile while keeping the user account active.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Profile soft-deleted"),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> softDeleteProfile(@PathVariable @Positive Long profileId) {
        profileService.softDeleteProfile(profileId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{profileId}/educations")
    @Operation(summary = "Add an education entry to an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Education entry added"),
            @ApiResponse(responseCode = "400", description = "Validation or year range error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EducationResponse> addEducation(
            @PathVariable @Positive Long profileId,
            @Valid @RequestBody CreateEducationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addEducation(profileId, request));
    }

    @GetMapping("/{profileId}/educations")
    @Operation(summary = "List education entries for an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Education entries returned"),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<EducationResponse>> getEducations(@PathVariable @Positive Long profileId) {
        return ResponseEntity.ok(profileService.getEducations(profileId));
    }

    @DeleteMapping("/{profileId}/educations/{educationId}")
    @Operation(summary = "Remove an education entry from an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Education entry removed"),
            @ApiResponse(responseCode = "404", description = "Profile or education entry not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> removeEducation(
            @PathVariable @Positive Long profileId,
            @PathVariable @Positive Long educationId) {
        profileService.removeEducation(profileId, educationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{profileId}/experiences")
    @Operation(summary = "Add a work experience entry to an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Experience entry added"),
            @ApiResponse(responseCode = "400", description = "Validation or date consistency error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ExperienceResponse> addExperience(
            @PathVariable @Positive Long profileId,
            @Valid @RequestBody CreateExperienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addExperience(profileId, request));
    }

    @GetMapping("/{profileId}/experiences")
    @Operation(summary = "List work experience entries for an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Experience entries returned"),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<ExperienceResponse>> getExperiences(@PathVariable @Positive Long profileId) {
        return ResponseEntity.ok(profileService.getExperiences(profileId));
    }

    @DeleteMapping("/{profileId}/experiences/{experienceId}")
    @Operation(summary = "Remove a work experience entry from an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Experience entry removed"),
            @ApiResponse(responseCode = "404", description = "Profile or experience entry not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> removeExperience(
            @PathVariable @Positive Long profileId,
            @PathVariable @Positive Long experienceId) {
        profileService.removeExperience(profileId, experienceId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{profileId}/skills")
    @Operation(summary = "Add a skill to an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Skill added"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate skill on profile", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<SkillResponse> addSkill(
            @PathVariable @Positive Long profileId,
            @Valid @RequestBody CreateSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.addSkill(profileId, request));
    }

    @GetMapping("/{profileId}/skills")
    @Operation(summary = "List skills for an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Skills returned"),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<SkillResponse>> getSkills(@PathVariable @Positive Long profileId) {
        return ResponseEntity.ok(profileService.getSkills(profileId));
    }

    @DeleteMapping("/{profileId}/skills/{skillId}")
    @Operation(summary = "Remove a skill from an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Skill removed"),
            @ApiResponse(responseCode = "404", description = "Profile or skill not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> removeSkill(
            @PathVariable @Positive Long profileId,
            @PathVariable @Positive Long skillId) {
        profileService.removeSkill(profileId, skillId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{profileId}/privacy")
    @Operation(summary = "Get privacy settings for an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Privacy settings returned"),
            @ApiResponse(responseCode = "404", description = "Active profile or settings not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PrivacySettingResponse> getPrivacySettings(@PathVariable @Positive Long profileId) {
        return ResponseEntity.ok(profileService.getPrivacySettings(profileId));
    }

    @PutMapping("/{profileId}/privacy")
    @Operation(summary = "Update privacy settings for an active profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Privacy settings updated"),
            @ApiResponse(responseCode = "404", description = "Active profile not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PrivacySettingResponse> updatePrivacySettings(
            @PathVariable @Positive Long profileId,
            @Valid @RequestBody UpdatePrivacyRequest request) {
        return ResponseEntity.ok(profileService.updatePrivacySettings(profileId, request));
    }
}
