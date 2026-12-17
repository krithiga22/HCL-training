package com.alumni.job.controller;

import com.alumni.job.entity.Job;
import com.alumni.job.repository.JobRepository;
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

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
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
class JobControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User alumniPoster;
    private User studentApplicant;
    private LocalDate futureDeadline;

    @BeforeEach
    void setUp() {
        alumniPoster = createUser("Karthik Alumni", "karthik.job@alumni.edu", "ALUMNI");
        studentApplicant = createUser("Meena Student", "meena.job@alumni.edu", "STUDENT");
        futureDeadline = LocalDate.now().plusDays(30);
    }

    @Test
    void jobCrudSearchApplicationsReferralsAndSoftDeleteWorkEndToEnd() throws Exception {
        // Student cannot post a job -> 403 Forbidden
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postedByUserId": %d,
                                  "title": "Intern",
                                  "company": "Acme",
                                  "location": "Chennai",
                                  "description": "Not allowed for students"
                                }
                                """.formatted(studentApplicant.getId())))
                .andExpect(status().isForbidden());

        // Invalid salary range -> 400 Bad Request
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postedByUserId": %d,
                                  "title": "Backend Engineer",
                                  "company": "HCLTech",
                                  "location": "Chennai",
                                  "description": "Java 21 developer role",
                                  "minSalary": 1500000.00,
                                  "maxSalary": 900000.00,
                                  "referralAvailable": true,
                                  "expiresAt": "%s"
                                }
                                """.formatted(alumniPoster.getId(), futureDeadline)))
                .andExpect(status().isBadRequest());

        // Alumni creates job -> 201 Created
        MvcResult createResult = mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postedByUserId": %d,
                                  "title": "Java Backend Developer",
                                  "company": "HCLTech",
                                  "location": "Chennai",
                                  "description": "Spring Boot and MySQL engineering team.",
                                  "minSalary": 800000.00,
                                  "maxSalary": 1400000.00,
                                  "referralAvailable": true,
                                  "expiresAt": "%s",
                                  "employmentType": "FULL_TIME"
                                }
                                """.formatted(alumniPoster.getId(), futureDeadline)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.employmentType").value("FULL_TIME"))
                .andReturn();

        Long jobId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Filter search finds the job
        mockMvc.perform(get("/api/v1/jobs")
                        .param("company", "HCL")
                        .param("referralAvailable", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(jobId));

        // Update job details
        mockMvc.perform(put("/api/v1/jobs/" + jobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Senior Java Backend Developer",
                                  "company": "HCLTech",
                                  "location": "Bengaluru",
                                  "description": "Updated Spring Boot role.",
                                  "minSalary": 1000000.00,
                                  "maxSalary": 1600000.00,
                                  "referralAvailable": true,
                                  "expiresAt": "%s"
                                }
                                """.formatted(futureDeadline)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Bengaluru"));

        // Student applies -> 201 Created; duplicate apply -> 409 Conflict
        MvcResult appResult = mockMvc.perform(post("/api/v1/jobs/" + jobId + "/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "applicantId": %d,
                                  "resumeUrl": "https://example.com/meena-resume.pdf",
                                  "coverNote": "Strong Java 21 project background."
                                }
                                """.formatted(studentApplicant.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();

        Long applicationId = objectMapper.readTree(appResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/jobs/" + jobId + "/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "applicantId": %d,
                                  "resumeUrl": "https://example.com/meena-resume.pdf"
                                }
                                """.formatted(studentApplicant.getId())))
                .andExpect(status().isConflict());

        // Poster shortlists applicant -> 200 OK
        mockMvc.perform(patch("/api/v1/jobs/" + jobId + "/applications/" + applicationId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorUserId": %d,
                                  "status": "SHORTLISTED"
                                }
                                """.formatted(alumniPoster.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHORTLISTED"));

        // Student requests referral and alumni approves
        MvcResult refResult = mockMvc.perform(post("/api/v1/jobs/" + jobId + "/referrals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "requesterId": %d,
                                  "alumniId": %d,
                                  "message": "Could you please refer me for this role?"
                                }
                                """.formatted(studentApplicant.getId(), alumniPoster.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        Long referralId = objectMapper.readTree(refResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/jobs/referrals/" + referralId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorUserId": %d,
                                  "status": "APPROVED"
                                }
                                """.formatted(alumniPoster.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // Close job, then soft delete
        mockMvc.perform(patch("/api/v1/jobs/" + jobId + "/close")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "actorUserId": %d }
                                """.formatted(alumniPoster.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mockMvc.perform(delete("/api/v1/jobs/" + jobId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/jobs/" + jobId))
                .andExpect(status().isNotFound());

        Job deletedJob = jobRepository.findById(jobId).orElseThrow();
        assertTrue(deletedJob.isDeleted());
        assertNotNull(deletedJob.getDeletedAt());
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
