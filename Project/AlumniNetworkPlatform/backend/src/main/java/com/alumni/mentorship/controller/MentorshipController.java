package com.alumni.mentorship.controller;

import com.alumni.common.response.PageResponse;
import com.alumni.mentorship.dto.CreateMentorRequest;
import com.alumni.mentorship.dto.CreateMentorshipRequest;
import com.alumni.mentorship.dto.MentorResponse;
import com.alumni.mentorship.dto.MentorshipRequestResponse;
import com.alumni.mentorship.dto.UpdateMentorRequest;
import com.alumni.mentorship.dto.UpdateMentorshipStatusRequest;
import com.alumni.mentorship.entity.MentorshipStatus;
import com.alumni.mentorship.service.MentorshipService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/mentorship")
@Tag(name = "Mentorship Management", description = "Alumni mentor directory, mentorship requests, capacity checks, and lifecycle transitions")
public class MentorshipController {

    private final MentorshipService mentorshipService;

    public MentorshipController(MentorshipService mentorshipService) {
        this.mentorshipService = mentorshipService;
    }

    @PostMapping("/mentors")
    @Operation(summary = "Register a mentor", description = "Allows ACTIVE ALUMNI or ADMIN users to register as mentors.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mentor registered"),
            @ApiResponse(responseCode = "400", description = "Validation error or inactive account", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "User lacks ALUMNI or ADMIN role", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Mentor already registered for user", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorResponse> registerMentor(@Valid @RequestBody CreateMentorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mentorshipService.registerMentor(request));
    }

    @GetMapping("/mentors")
    @Operation(summary = "Search active mentors", description = "Filters by expertise and availability with pagination and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentors page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<MentorResponse>> getActiveMentors(
            @Parameter(description = "Expertise substring filter", example = "Spring Boot") @RequestParam(required = false) String expertise,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, yearsOfExperience, maxMentees, available, createdAt)", example = "id") @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(mentorshipService.getActiveMentors(expertise, available, page, size, sortBy, sortDir));
    }

    @GetMapping("/mentors/{mentorId}")
    @Operation(summary = "Get an active mentor by mentor ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentor found"),
            @ApiResponse(responseCode = "404", description = "Active mentor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorResponse> getMentorById(@PathVariable @Positive Long mentorId) {
        return ResponseEntity.ok(mentorshipService.getMentorById(mentorId));
    }

    @GetMapping("/mentors/user/{userId}")
    @Operation(summary = "Get an active mentor by user ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentor found"),
            @ApiResponse(responseCode = "404", description = "Active user or mentor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorResponse> getMentorByUserId(@PathVariable @Positive Long userId) {
        return ResponseEntity.ok(mentorshipService.getMentorByUserId(userId));
    }

    @PutMapping("/mentors/{mentorId}")
    @Operation(summary = "Update an active mentor")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentor updated"),
            @ApiResponse(responseCode = "400", description = "Validation error or maxMentees below current accepted count", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active mentor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorResponse> updateMentor(
            @PathVariable @Positive Long mentorId,
            @Valid @RequestBody UpdateMentorRequest request) {
        return ResponseEntity.ok(mentorshipService.updateMentor(mentorId, request));
    }

    @DeleteMapping("/mentors/{mentorId}")
    @Operation(summary = "Soft delete a mentor", description = "Sets is_deleted=true and available=false while preserving request history.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mentor soft-deleted"),
            @ApiResponse(responseCode = "404", description = "Active mentor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> softDeleteMentor(@PathVariable @Positive Long mentorId) {
        mentorshipService.softDeleteMentor(mentorId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/requests")
    @Operation(summary = "Submit a mentorship request", description = "Locks the mentor row inside the transaction to enforce maxMentees capacity safely.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mentorship request submitted"),
            @ApiResponse(responseCode = "400", description = "Mentor unavailable, at capacity, or self-request", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Mentor or student not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Active PENDING/ACCEPTED request already exists", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorshipRequestResponse> submitRequest(
            @Valid @RequestBody CreateMentorshipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mentorshipService.submitRequest(request));
    }

    @GetMapping("/requests/{requestId}")
    @Operation(summary = "Get mentorship request details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentorship request found"),
            @ApiResponse(responseCode = "404", description = "Mentorship request not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorshipRequestResponse> getRequestById(@PathVariable @Positive Long requestId) {
        return ResponseEntity.ok(mentorshipService.getRequestById(requestId));
    }

    @GetMapping("/requests/mentor/{mentorId}")
    @Operation(summary = "List mentorship requests received by a mentor")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentor requests page returned"),
            @ApiResponse(responseCode = "404", description = "Active mentor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<MentorshipRequestResponse>> getRequestsForMentor(
            @PathVariable @Positive Long mentorId,
            @RequestParam(required = false) MentorshipStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(
                mentorshipService.getRequestsForMentor(mentorId, status, page, size, sortBy, sortDir)
        );
    }

    @GetMapping("/requests/student/{studentId}")
    @Operation(summary = "List mentorship requests for a student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student requests page returned"),
            @ApiResponse(responseCode = "404", description = "Active student not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<MentorshipRequestResponse>> getRequestsForStudent(
            @PathVariable @Positive Long studentId,
            @RequestParam(required = false) MentorshipStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(
                mentorshipService.getRequestsForStudent(studentId, status, page, size, sortBy, sortDir)
        );
    }

    @PatchMapping("/requests/{requestId}/status")
    @Operation(summary = "Update mentorship request status", description = "Mentor/ADMIN can ACCEPTED, REJECTED, or COMPLETED; student/ADMIN can CANCELLED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mentorship request status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition or mentor capacity full", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor not authorized for status transition", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Mentorship request or actor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<MentorshipRequestResponse> updateRequestStatus(
            @PathVariable @Positive Long requestId,
            @Valid @RequestBody UpdateMentorshipStatusRequest request) {
        return ResponseEntity.ok(mentorshipService.updateRequestStatus(requestId, request));
    }
}
