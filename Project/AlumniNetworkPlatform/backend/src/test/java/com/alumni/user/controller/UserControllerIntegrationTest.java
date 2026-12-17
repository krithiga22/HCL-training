package com.alumni.user.controller;

import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.Role;
import com.alumni.user.entity.User;
import com.alumni.user.repository.RoleRepository;
import com.alumni.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerAlumniHashesPasswordAndExcludesPasswordFromResponse() throws Exception {
        String body = """
                {
                  "fullName": "Priya Nair",
                  "email": "Priya.Nair@Alumni.Edu",
                  "password": "Password@123",
                  "role": "ALUMNI"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("priya.nair@alumni.edu"))
                .andExpect(jsonPath("$.accountStatus").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        Long userId = json.get("id").asLong();

        User saved = userRepository.findById(userId).orElseThrow();
        assertNotEquals("Password@123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("Password@123", saved.getPasswordHash()));
    }

    @Test
    void publicRegistrationRejectsPrivilegedAdminRole() throws Exception {
        String body = """
                {
                  "fullName": "Attacker",
                  "email": "attacker@alumni.edu",
                  "password": "Password@123",
                  "role": "ADMIN"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void duplicateEmailReturnsConflictAndInvalidInputReturnsBadRequest() throws Exception {
        String body = """
                {
                  "fullName": "Kumaravel",
                  "email": "kumar@alumni.edu",
                  "password": "Password@123",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));

        String invalidBody = """
                {
                  "fullName": "",
                  "email": "not-an-email",
                  "password": "123",
                  "role": "STUDENT"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void updateAndSoftDeletePreserveRowAndHideFromActiveQueries() throws Exception {
        String createBody = """
                {
                  "fullName": "Divya Bharathi",
                  "email": "divya@alumni.edu",
                  "password": "Password@123",
                  "role": "STUDENT"
                }
                """;

        MvcResult createdResult = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        Long userId = objectMapper.readTree(createdResult.getResponse().getContentAsString())
                .get("id").asLong();

        String updateBody = """
                {
                  "fullName": "Divya B",
                  "email": "divya.updated@alumni.edu"
                }
                """;

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Divya B"))
                .andExpect(jsonPath("$.email").value("divya.updated@alumni.edu"));

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isNotFound());

        User raw = userRepository.findById(userId).orElseThrow();
        assertTrue(raw.isDeleted());
        assertFalse(raw.isEnabled());
        assertNotNull(raw.getDeletedAt());
    }

    @Test
    void alumniVerificationWorkflowRequiresAdminAndActivatesAccount() throws Exception {
        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        User admin = new User();
        admin.setFullName("Portal Admin");
        admin.setEmail("admin.portal@alumni.edu");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setRoles(new HashSet<>(Set.of(adminRole)));
        User savedAdmin = userRepository.saveAndFlush(admin);

        String registerAlumni = """
                {
                  "fullName": "Vikram Raj",
                  "email": "vikram@alumni.edu",
                  "password": "Password@123",
                  "role": "ALUMNI"
                }
                """;

        MvcResult alumniRes = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerAlumni))
                .andExpect(status().isCreated())
                .andReturn();
        Long alumniId = objectMapper.readTree(alumniRes.getResponse().getContentAsString())
                .get("id").asLong();

        String submitVerification = """
                {
                  "graduationYear": 2020,
                  "department": "IT",
                  "rollNumber": "IT2020-011"
                }
                """;

        mockMvc.perform(post("/api/v1/users/{id}/verification", alumniId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitVerification))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Non-admin cannot approve verification
        String nonAdminReview = """
                {
                  "adminUserId": %d,
                  "status": "APPROVED",
                  "remarks": "Self-approval attempt"
                }
                """.formatted(alumniId);

        mockMvc.perform(patch("/api/v1/users/{id}/verification", alumniId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nonAdminReview))
                .andExpect(status().isForbidden());

        // Real admin approves verification and activates the alumni account
        String adminReview = """
                {
                  "adminUserId": %d,
                  "status": "APPROVED",
                  "remarks": "Verified against college records"
                }
                """.formatted(savedAdmin.getId());

        mockMvc.perform(patch("/api/v1/users/{id}/verification", alumniId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminReview))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        User approvedAlumni = userRepository.findById(alumniId).orElseThrow();
        assertEquals(AccountStatus.ACTIVE, approvedAlumni.getAccountStatus());
    }

    @Test
    void invalidPathIdAndInvalidSortFieldReturnStructuredBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/users/-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors").isArray());

        mockMvc.perform(get("/api/v1/users")
                        .param("sortBy", "passwordHash")
                        .param("sortDir", "ASC"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"));

        mockMvc.perform(get("/api/v1/users")
                        .param("sortBy", "fullName")
                        .param("sortDir", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
