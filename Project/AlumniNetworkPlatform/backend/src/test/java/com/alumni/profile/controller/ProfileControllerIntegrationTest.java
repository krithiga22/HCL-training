package com.alumni.profile.controller;

import com.alumni.profile.entity.Profile;
import com.alumni.profile.repository.ProfileRepository;
import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.Role;
import com.alumni.user.entity.User;
import com.alumni.user.repository.RoleRepository;
import com.alumni.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User activeAlumni;
    private User viewerStudent;

    @BeforeEach
    void setUpUser() {
        Role alumniRole = roleRepository.findByName("ALUMNI").orElseThrow();
        User user = new User();
        user.setFullName("Arun Kumar");
        user.setEmail("arun.profile@alumni.edu");
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setRoles(new HashSet<>(Set.of(alumniRole)));
        activeAlumni = userRepository.save(user);

        Role studentRole = roleRepository.findByName("STUDENT").orElseThrow();
        User viewer = new User();
        viewer.setFullName("Viewer Student");
        viewer.setEmail("viewer.profile@alumni.edu");
        viewer.setPasswordHash(passwordEncoder.encode("Password@123"));
        viewer.setAccountStatus(AccountStatus.ACTIVE);
        viewer.setRoles(new HashSet<>(Set.of(studentRole)));
        viewerStudent = userRepository.save(viewer);
    }

    @Test
    void createSearchUpdateAndPrivacyMaskingWorkEndToEnd() throws Exception {
        String createBody = """
                {
                  "userId": %d,
                  "headline": "Backend Developer",
                  "bio": "Working with Java 21 and Spring Boot",
                  "department": "IT",
                  "graduationYear": 2020,
                  "currentCompany": "HCLTech",
                  "designation": "Software Engineer",
                  "location": "Chennai",
                  "phone": "+91-9876543210",
                  "linkedinUrl": "https://linkedin.com/in/arun",
                  "githubUrl": "https://github.com/arun"
                }
                """.formatted(activeAlumni.getId());

        MvcResult createdResult = mockMvc
                .perform(post("/api/v1/profiles").with(user(activeAlumni.getEmail()).roles("ALUMNI"))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.userId").value(activeAlumni.getId()))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.email").value("arun.profile@alumni.edu"))
                .andExpect(jsonPath("$.phone").value("+91-9876543210"))
                .andExpect(jsonPath("$.currentCompany").value("HCLTech")).andReturn();

        Long profileId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        // Non-owner GET applies default privacy (email and phone hidden)
        mockMvc.perform(get("/api/v1/profiles/" + profileId).with(user(viewerStudent.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(nullValue()))
                .andExpect(jsonPath("$.phone").value(nullValue()))
                .andExpect(jsonPath("$.currentCompany").value("HCLTech"));

        // Duplicate profile for same user returns 409 Conflict
        mockMvc.perform(post("/api/v1/profiles").with(user(activeAlumni.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content(createBody)).andExpect(status().isConflict());

        // Owner view with applyPrivacy=false exposes email and phone
        mockMvc.perform(get("/api/v1/profiles/user/" + activeAlumni.getId())
                .with(user(activeAlumni.getEmail()).roles("ALUMNI")).param("applyPrivacy", "false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("arun.profile@alumni.edu"))
                .andExpect(jsonPath("$.phone").value("+91-9876543210"));

        // Search directory filters by department and company
        mockMvc.perform(get("/api/v1/profiles").with(user(viewerStudent.getEmail()).roles("STUDENT"))
                .param("department", "IT").param("company", "HCL")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1))).andExpect(jsonPath("$.content[0].id").value(profileId));

        // Update privacy to show email and hide company
        String privacyBody = """
                {
                  "showEmail": true,
                  "showPhone": false,
                  "showCompany": false,
                  "showLocation": true,
                  "showLinkedin": true
                }
                """;

        mockMvc.perform(
                put("/api/v1/profiles/" + profileId + "/privacy").with(user(activeAlumni.getEmail()).roles("ALUMNI"))
                        .contentType(MediaType.APPLICATION_JSON).content(privacyBody))
                .andExpect(status().isOk()).andExpect(jsonPath("$.showEmail").value(true))
                .andExpect(jsonPath("$.showCompany").value(false));

        mockMvc.perform(get("/api/v1/profiles/" + profileId).with(user(viewerStudent.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("arun.profile@alumni.edu"))
                .andExpect(jsonPath("$.currentCompany").value(nullValue()));
    }

    @Test
    void educationExperienceSkillsAndSoftDeletePreserveUserAccount() throws Exception {
        String createProfile = """
                {
                  "userId": %d,
                  "department": "CSE",
                  "graduationYear": 2021
                }
                """.formatted(activeAlumni.getId());

        MvcResult createdResult = mockMvc
                .perform(post("/api/v1/profiles").with(user(activeAlumni.getEmail()).roles("ALUMNI"))
                        .contentType(MediaType.APPLICATION_JSON).content(createProfile))
                .andExpect(status().isCreated()).andReturn();

        Long profileId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        // Add education
        String eduBody = """
                {
                  "institution": "Anna University",
                  "degree": "B.E.",
                  "fieldOfStudy": "Computer Science",
                  "startYear": 2017,
                  "endYear": 2021
                }
                """;
        MvcResult eduRes = mockMvc
                .perform(post("/api/v1/profiles/" + profileId + "/educations")
                        .with(user(activeAlumni.getEmail()).roles("ALUMNI")).contentType(MediaType.APPLICATION_JSON)
                        .content(eduBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.institution").value("Anna University"))
                .andReturn();
        Long eduId = objectMapper.readTree(eduRes.getResponse().getContentAsString()).get("id").asLong();

        // Add experience
        String expBody = """
                {
                  "company": "HCLTech",
                  "title": "Software Engineer",
                  "location": "Chennai",
                  "startDate": "2021-07-01",
                  "current": true
                }
                """;
        mockMvc.perform(post("/api/v1/profiles/" + profileId + "/experiences")
                .with(user(activeAlumni.getEmail()).roles("ALUMNI")).contentType(MediaType.APPLICATION_JSON)
                .content(expBody)).andExpect(status().isCreated()).andExpect(jsonPath("$.current").value(true));

        // Add skill and test duplicate rejection
        String skillBody = """
                {
                  "name": "Spring Boot",
                  "proficiency": "ADVANCED"
                }
                """;
        MvcResult skillRes = mockMvc
                .perform(post("/api/v1/profiles/" + profileId + "/skills")
                        .with(user(activeAlumni.getEmail()).roles("ALUMNI")).contentType(MediaType.APPLICATION_JSON)
                        .content(skillBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Spring Boot")).andReturn();
        Long skillId = objectMapper.readTree(skillRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/profiles/" + profileId + "/skills")
                .with(user(activeAlumni.getEmail()).roles("ALUMNI")).contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "name": "spring boot",
                          "proficiency": "EXPERT"
                        }
                        """)).andExpect(status().isConflict());

        // Remove education and skill
        mockMvc.perform(delete("/api/v1/profiles/" + profileId + "/educations/" + eduId)
                .with(user(activeAlumni.getEmail()).roles("ALUMNI"))).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/profiles/" + profileId + "/skills/" + skillId)
                .with(user(activeAlumni.getEmail()).roles("ALUMNI"))).andExpect(status().isNoContent());

        // Soft delete profile
        mockMvc.perform(delete("/api/v1/profiles/" + profileId).with(user(activeAlumni.getEmail()).roles("ALUMNI")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/profiles/" + profileId).with(user(activeAlumni.getEmail()).roles("ALUMNI")))
                .andExpect(status().isNotFound());

        // Verify record kept with isDeleted=true and user still active
        Profile deletedProfile = profileRepository.findById(profileId).orElseThrow();
        assertTrue(deletedProfile.isDeleted());
        assertNotNull(deletedProfile.getDeletedAt());

        User userAfterProfileDelete = userRepository.findByIdAndIsDeletedFalse(activeAlumni.getId()).orElseThrow();
        assertFalse(userAfterProfileDelete.isDeleted());
    }
}
