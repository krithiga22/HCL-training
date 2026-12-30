package com.alumni.event.controller;

import com.alumni.event.entity.Event;
import com.alumni.event.repository.EventRepository;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
class EventControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User organizer;
    private User reviewer;
    private User adminUser;
    private User studentAttendee;
    private Instant futureDate;

    @BeforeEach
    void setUp() {
        organizer = createUser("Organizer Alumni", "org.event@alumni.edu", "ALUMNI");
        reviewer = createUser("Event Reviewer", "rev.event@alumni.edu", "EVENT_REVIEWER");
        adminUser = createUser("Portal Admin", "adm.event@alumni.edu", "ADMIN");
        studentAttendee = createUser("Student User", "stu.event@alumni.edu", "STUDENT");
        futureDate = Instant.now().plus(14, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
    }

    @Test
    void eventReviewWorkflowEnforcesRoleSeparationAndHistory() throws Exception {
        String createBody = """
                {
                  "createdByUserId": %d,
                  "title": "Spring Boot Workshop",
                  "description": "Hands-on backend architecture session",
                  "eventDate": "%s",
                  "location": "Auditorium",
                  "capacity": 50
                }
                """.formatted(organizer.getId(), futureDate);

        MvcResult createResult = mockMvc
                .perform(post("/api/v1/events").with(user(organizer.getEmail()).roles("ALUMNI"))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("DRAFT")).andReturn();

        Long eventId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Update draft event
        String updateBody = """
                {
                  "title": "Spring Boot & MySQL Workshop",
                  "description": "Updated description",
                  "eventDate": "%s",
                  "location": "Main Hall",
                  "capacity": 80
                }
                """.formatted(futureDate);

        mockMvc.perform(put("/api/v1/events/" + eventId).with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content(updateBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Boot & MySQL Workshop"));

        // Submit for review
        mockMvc.perform(post("/api/v1/events/" + eventId + "/submit").with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "actorUserId": %d }
                        """.formatted(organizer.getId()))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));

        // ADMIN without EVENT_REVIEWER role cannot review events
        mockMvc.perform(post("/api/v1/events/" + eventId + "/reviews").with(user(adminUser.getEmail()).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "decision": "APPROVED",
                          "comments": "Admin trying to approve"
                        }
                        """)).andExpect(status().isForbidden());

        // EVENT_REVIEWER requests changes without comments -> 400
        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/reviews").with(user(reviewer.getEmail()).roles("EVENT_REVIEWER"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                  "decision": "CHANGES_REQUESTED",
                                  "comments": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        // EVENT_REVIEWER requests changes with comment -> CHANGES_REQUESTED
        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/reviews").with(user(reviewer.getEmail()).roles("EVENT_REVIEWER"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                  "decision": "CHANGES_REQUESTED",
                                  "comments": "Please mention prerequisite skills."
                                }
                                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.decision").value("CHANGES_REQUESTED"));

        // Resubmit and approve
        mockMvc.perform(post("/api/v1/events/" + eventId + "/submit").with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "actorUserId": %d }
                        """.formatted(organizer.getId()))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));

        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/reviews").with(user(reviewer.getEmail()).roles("EVENT_REVIEWER"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                  "decision": "APPROVED",
                                  "comments": "All details look good."
                                }
                                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.decision").value("APPROVED"));

        mockMvc.perform(get("/api/v1/events/" + eventId + "/reviews").with(user(organizer.getEmail()).roles("ALUMNI")))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));

        // Publish approved event
        mockMvc.perform(patch("/api/v1/events/" + eventId + "/publish").with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "actorUserId": %d }
                        """.formatted(organizer.getId()))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void rsvpCapacityCancellationAndSoftDeleteWorkEndToEnd() throws Exception {
        String createBody = """
                {
                  "createdByUserId": %d,
                  "title": "1-on-1 Career Clinic",
                  "description": "Single seat coaching slot",
                  "eventDate": "%s",
                  "location": "Room 101",
                  "capacity": 1
                }
                """.formatted(organizer.getId(), futureDate);

        MvcResult createResult = mockMvc
                .perform(post("/api/v1/events").with(user(organizer.getEmail()).roles("ALUMNI"))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated()).andReturn();

        Long eventId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // RSVP on DRAFT event is blocked
        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/rsvps").with(user(studentAttendee.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                { "userId": %d }
                                """.formatted(studentAttendee.getId())))
                .andExpect(status().isBadRequest());

        // Move through submit -> approve -> publish
        mockMvc.perform(post("/api/v1/events/" + eventId + "/submit").with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "actorUserId": %d }
                        """.formatted(organizer.getId()))).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/reviews").with(user(reviewer.getEmail()).roles("EVENT_REVIEWER"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                  "decision": "APPROVED",
                                  "comments": "Approved"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/v1/events/" + eventId + "/publish").with(user(organizer.getEmail()).roles("ALUMNI"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "actorUserId": %d }
                        """.formatted(organizer.getId()))).andExpect(status().isOk());

        // Student reserves the 1 available seat
        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/rsvps").with(user(studentAttendee.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                { "userId": %d }
                                """.formatted(studentAttendee.getId())))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Duplicate RSVP -> 409 Conflict
        mockMvc.perform(
                post("/api/v1/events/" + eventId + "/rsvps").with(user(studentAttendee.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                { "userId": %d }
                                """.formatted(studentAttendee.getId())))
                .andExpect(status().isConflict());

        // Second user blocked because capacity=1 is full -> 400
        mockMvc.perform(post("/api/v1/events/" + eventId + "/rsvps").with(user(adminUser.getEmail()).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "userId": %d }
                        """.formatted(adminUser.getId()))).andExpect(status().isBadRequest());

        // Student cancels -> admin can now RSVP
        mockMvc.perform(delete("/api/v1/events/" + eventId + "/rsvps/" + studentAttendee.getId())
                .with(user(studentAttendee.getEmail()).roles("STUDENT"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(post("/api/v1/events/" + eventId + "/rsvps").with(user(adminUser.getEmail()).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        { "userId": %d }
                        """.formatted(adminUser.getId()))).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Soft delete event
        mockMvc.perform(delete("/api/v1/events/" + eventId).with(user(organizer.getEmail()).roles("ALUMNI")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/events/" + eventId).with(user(organizer.getEmail()).roles("ALUMNI")))
                .andExpect(status().isNotFound());

        Event deletedEvent = eventRepository.findById(eventId).orElseThrow();
        assertTrue(deletedEvent.isDeleted());
        assertNotNull(deletedEvent.getDeletedAt());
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
