package com.alumni.notification.controller;

import com.alumni.notification.entity.Notification;
import com.alumni.notification.repository.NotificationRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User recipient;

    @BeforeEach
    void setUp() {
        Role studentRole = roleRepository.findByName("STUDENT").orElseThrow();
        User user = new User();
        user.setFullName("Neha Student");
        user.setEmail("neha.notify@alumni.edu");
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setRoles(new HashSet<>(Set.of(studentRole)));
        recipient = userRepository.save(user);
    }

    @Test
    void notificationCrudReadTrackingAndSoftDeleteWorkEndToEnd() throws Exception {
        MvcResult firstRes = mockMvc
                .perform(post("/api/v1/notifications").with(user(recipient.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                  "recipientId": %d,
                                  "type": "MENTORSHIP_UPDATE",
                                  "title": "Mentorship Request Accepted",
                                  "message": "Your mentor has accepted your request.",
                                  "referenceType": "MENTORSHIP_REQUEST",
                                  "referenceId": 10
                                }
                                """.formatted(recipient.getId())))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.read").value(false)).andReturn();

        Long firstId = objectMapper.readTree(firstRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/notifications").with(user(recipient.getEmail()).roles("STUDENT"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "recipientId": %d,
                          "type": "EVENT_REMINDER",
                          "title": "Upcoming Tech Meetup",
                          "message": "Event starts tomorrow at 10 AM.",
                          "referenceType": "EVENT",
                          "referenceId": 5
                        }
                        """.formatted(recipient.getId()))).andExpect(status().isCreated());

        // Check unread count = 2
        mockMvc.perform(get("/api/v1/notifications/user/" + recipient.getId() + "/unread-count")
                .with(user(recipient.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(2));

        // Mark first notification read
        mockMvc.perform(
                patch("/api/v1/notifications/" + firstId + "/read").with(user(recipient.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.read").value(true));

        mockMvc.perform(get("/api/v1/notifications/user/" + recipient.getId() + "/unread-count")
                .with(user(recipient.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1));

        // Update first notification details
        mockMvc.perform(put("/api/v1/notifications/" + firstId).with(user(recipient.getEmail()).roles("STUDENT"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "type": "MENTORSHIP_UPDATE",
                          "title": "Mentorship Session Scheduled",
                          "message": "Your session is scheduled for Friday.",
                          "read": true
                        }
                        """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Mentorship Session Scheduled"));

        // Mark all remaining notifications read
        mockMvc.perform(patch("/api/v1/notifications/user/" + recipient.getId() + "/read-all")
                .with(user(recipient.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedCount").value(1));

        mockMvc.perform(get("/api/v1/notifications/user/" + recipient.getId() + "/unread-count")
                .with(user(recipient.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));

        // Soft delete first notification
        mockMvc.perform(delete("/api/v1/notifications/" + firstId).with(user(recipient.getEmail()).roles("STUDENT")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/notifications/" + firstId).with(user(recipient.getEmail()).roles("STUDENT")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/notifications/user/" + recipient.getId())
                .with(user(recipient.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        Notification deletedNotification = notificationRepository.findById(firstId).orElseThrow();
        assertTrue(deletedNotification.isDeleted());
        assertNotNull(deletedNotification.getDeletedAt());
    }
}
