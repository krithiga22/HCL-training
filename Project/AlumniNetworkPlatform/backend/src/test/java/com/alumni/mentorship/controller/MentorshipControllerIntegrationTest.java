package com.alumni.mentorship.controller;

import com.alumni.mentorship.entity.Mentor;
import com.alumni.mentorship.repository.MentorRepository;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MentorshipControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private MentorRepository mentorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User alumniUser;
    private User studentOne;
    private User studentTwo;

    @BeforeEach
    void setUp() {
        alumniUser = createUser("Deepak Mentor", "deepak.mentor@alumni.edu", "ALUMNI");
        studentOne = createUser("Riya Student", "riya.mentee@alumni.edu", "STUDENT");
        studentTwo = createUser("Vikram Student", "vikram.mentee@alumni.edu", "STUDENT");
    }

    @Test
    void mentorRegistrationCapacityWorkflowAndSoftDeleteWorkEndToEnd() throws Exception {
        // Student cannot register as mentor -> 403 Forbidden
        mockMvc.perform(post("/api/v1/mentorship/mentors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": %d,
                                  "expertiseArea": "Java",
                                  "yearsOfExperience": 1,
                                  "maxMentees": 2,
                                  "available": true
                                }
                                """.formatted(studentOne.getId())))
                .andExpect(status().isForbidden());

        // Alumni registers as mentor with maxMentees = 1
        MvcResult mentorResult = mockMvc.perform(post("/api/v1/mentorship/mentors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": %d,
                                  "expertiseArea": "Java 21, Spring Boot, System Design",
                                  "yearsOfExperience": 6,
                                  "maxMentees": 1,
                                  "available": true,
                                  "bio": "Helping final-year students prepare for backend interviews."
                                }
                                """.formatted(alumniUser.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remainingCapacity").value(1))
                .andReturn();

        Long mentorId = objectMapper.readTree(mentorResult.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate mentor registration -> 409 Conflict
        mockMvc.perform(post("/api/v1/mentorship/mentors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": %d,
                                  "expertiseArea": "Java",
                                  "yearsOfExperience": 6,
                                  "maxMentees": 2,
                                  "available": true
                                }
                                """.formatted(alumniUser.getId())))
                .andExpect(status().isConflict());

        // Search active mentors by expertise
        mockMvc.perform(get("/api/v1/mentorship/mentors")
                        .param("expertise", "Spring Boot")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(mentorId));

        // Update mentor bio
        mockMvc.perform(put("/api/v1/mentorship/mentors/" + mentorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "expertiseArea": "Java 21, Spring Boot, MySQL",
                                  "yearsOfExperience": 7,
                                  "maxMentees": 1,
                                  "available": true,
                                  "bio": "Updated mentor bio"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yearsOfExperience").value(7));

        // Student 1 submits mentorship request
        MvcResult reqOneResult = mockMvc.perform(post("/api/v1/mentorship/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mentorId": %d,
                                  "studentId": %d,
                                  "topic": "Spring Boot Architecture",
                                  "message": "Looking for weekly guidance."
                                }
                                """.formatted(mentorId, studentOne.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        Long reqOneId = objectMapper.readTree(reqOneResult.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate active request by Student 1 -> 409 Conflict
        mockMvc.perform(post("/api/v1/mentorship/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mentorId": %d,
                                  "studentId": %d,
                                  "topic": "Duplicate Request"
                                }
                                """.formatted(mentorId, studentOne.getId())))
                .andExpect(status().isConflict());

        // Student cannot accept their own mentorship request -> 403 Forbidden
        mockMvc.perform(patch("/api/v1/mentorship/requests/" + reqOneId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorUserId": %d,
                                  "status": "ACCEPTED"
                                }
                                """.formatted(studentOne.getId())))
                .andExpect(status().isForbidden());

        // Mentor accepts Student 1 -> capacity becomes full (0 remaining)
        mockMvc.perform(patch("/api/v1/mentorship/requests/" + reqOneId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorUserId": %d,
                                  "status": "ACCEPTED"
                                }
                                """.formatted(alumniUser.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/v1/mentorship/mentors/" + mentorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeMenteeCount").value(1))
                .andExpect(jsonPath("$.remainingCapacity").value(0));

        // Student 2 blocked because maxMentees=1 is full -> 400 Bad Request
        mockMvc.perform(post("/api/v1/mentorship/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mentorId": %d,
                                  "studentId": %d,
                                  "topic": "SQL Performance"
                                }
                                """.formatted(mentorId, studentTwo.getId())))
                .andExpect(status().isBadRequest());

        // Mentor completes Student 1's mentorship -> frees slot
        mockMvc.perform(patch("/api/v1/mentorship/requests/" + reqOneId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorUserId": %d,
                                  "status": "COMPLETED"
                                }
                                """.formatted(alumniUser.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Student 2 can now request mentorship
        mockMvc.perform(post("/api/v1/mentorship/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mentorId": %d,
                                  "studentId": %d,
                                  "topic": "SQL Performance"
                                }
                                """.formatted(mentorId, studentTwo.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Soft delete mentor
        mockMvc.perform(delete("/api/v1/mentorship/mentors/" + mentorId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/mentorship/mentors/" + mentorId))
                .andExpect(status().isNotFound());

        Mentor deletedMentor = mentorRepository.findById(mentorId).orElseThrow();
        assertTrue(deletedMentor.isDeleted());
        assertFalse(deletedMentor.isAvailable());
        assertNotNull(deletedMentor.getDeletedAt());
    }

    private User createUser(String name, String email, String roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setRoles(new HashSet<>(Set.of(role)));
        return userRepository.save(user);
    }
}
