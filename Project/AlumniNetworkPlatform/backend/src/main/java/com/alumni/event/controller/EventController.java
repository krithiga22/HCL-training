package com.alumni.event.controller;

import com.alumni.common.response.PageResponse;
import com.alumni.event.dto.CreateEventRequest;
import com.alumni.event.dto.EventActorRequest;
import com.alumni.event.dto.EventResponse;
import com.alumni.event.dto.EventReviewResponse;
import com.alumni.event.dto.EventRsvpRequest;
import com.alumni.event.dto.EventRsvpResponse;
import com.alumni.event.dto.SubmitEventReviewRequest;
import com.alumni.event.dto.UpdateEventRequest;
import com.alumni.event.entity.EventStatus;
import com.alumni.event.entity.RsvpStatus;
import com.alumni.event.service.EventService;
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

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Event Management", description = "Event lifecycle, reviewer workflow, publication, capacity tracking, and RSVPs")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @Operation(summary = "Create a new event", description = "Creates an event in DRAFT status for an ACTIVE user with a future eventDate.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Draft event created"),
            @ApiResponse(responseCode = "400", description = "Validation or business rule error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active creator user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request));
    }

    @GetMapping
    @Operation(summary = "Search active events", description = "Filters by status and location with pagination and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Events page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<EventResponse>> getActiveEvents(
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) String location,
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, title, eventDate, capacity, status, createdAt)", example = "eventDate") @RequestParam(defaultValue = "eventDate") String sortBy,
            @Parameter(description = "Sort direction (ASC or DESC)", example = "ASC") @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(eventService.getActiveEvents(status, location, page, size, sortBy, sortDir));
    }

    @GetMapping("/{eventId}")
    @Operation(summary = "Get an active event by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event found"),
            @ApiResponse(responseCode = "404", description = "Active event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> getEventById(@PathVariable @Positive Long eventId) {
        return ResponseEntity.ok(eventService.getEventById(eventId));
    }

    @PutMapping("/{eventId}")
    @Operation(summary = "Update a DRAFT or CHANGES_REQUESTED event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event updated"),
            @ApiResponse(responseCode = "400", description = "Validation, status, or capacity error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody UpdateEventRequest request) {
        return ResponseEntity.ok(eventService.updateEvent(eventId, request));
    }

    @DeleteMapping("/{eventId}")
    @Operation(summary = "Soft delete an event")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Event soft-deleted"),
            @ApiResponse(responseCode = "404", description = "Active event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> softDeleteEvent(@PathVariable @Positive Long eventId) {
        eventService.softDeleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{eventId}/submit")
    @Operation(summary = "Submit event for review", description = "Transitions DRAFT or CHANGES_REQUESTED event to PENDING_REVIEW.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event submitted for review"),
            @ApiResponse(responseCode = "400", description = "Invalid state or past eventDate", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor is not event creator or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> submitForReview(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody EventActorRequest request) {
        return ResponseEntity.ok(eventService.submitForReview(eventId, request));
    }

    @PostMapping("/{eventId}/reviews")
    @Operation(summary = "Review a pending event (requires EVENT_REVIEWER role)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event review recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid state or missing comments for rejection/changes", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Reviewer lacks EVENT_REVIEWER role or is the creator", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or reviewer not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventReviewResponse> reviewEvent(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody SubmitEventReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.reviewEvent(eventId, request));
    }

    @GetMapping("/{eventId}/reviews")
    @Operation(summary = "Get review history for an active event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review history returned"),
            @ApiResponse(responseCode = "404", description = "Active event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<EventReviewResponse>> getEventReviews(@PathVariable @Positive Long eventId) {
        return ResponseEntity.ok(eventService.getEventReviews(eventId));
    }

    @PatchMapping("/{eventId}/publish")
    @Operation(summary = "Publish an APPROVED event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event published"),
            @ApiResponse(responseCode = "400", description = "Event is not APPROVED or date is in the past", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor is not event creator or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or actor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> publishEvent(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody EventActorRequest request) {
        return ResponseEntity.ok(eventService.publishEvent(eventId, request));
    }

    @PatchMapping("/{eventId}/cancel")
    @Operation(summary = "Cancel an event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event cancelled"),
            @ApiResponse(responseCode = "400", description = "Event is already CANCELLED or REJECTED", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor is not event creator or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or actor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventResponse> cancelEvent(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody EventActorRequest request) {
        return ResponseEntity.ok(eventService.cancelEvent(eventId, request));
    }

    @PostMapping("/{eventId}/rsvps")
    @Operation(summary = "Register an RSVP for a PUBLISHED event", description = "Locks the event row inside the transaction to enforce capacity safely.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "RSVP confirmed"),
            @ApiResponse(responseCode = "400", description = "Event not PUBLISHED, expired, or full capacity reached", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "User already has a confirmed RSVP", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventRsvpResponse> rsvpForEvent(
            @PathVariable @Positive Long eventId,
            @Valid @RequestBody EventRsvpRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.rsvpForEvent(eventId, request));
    }

    @GetMapping("/{eventId}/rsvps")
    @Operation(summary = "List RSVPs for an active event with pagination and sorting")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "RSVPs page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<EventRsvpResponse>> getEventRsvps(
            @PathVariable @Positive Long eventId,
            @RequestParam(required = false) RsvpStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "registeredAt") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(eventService.getEventRsvps(eventId, status, page, size, sortBy, sortDir));
    }

    @DeleteMapping("/{eventId}/rsvps/{userId}")
    @Operation(summary = "Cancel a user's RSVP for an event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "RSVP cancelled"),
            @ApiResponse(responseCode = "400", description = "RSVP already cancelled", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event or RSVP not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EventRsvpResponse> cancelRsvp(
            @PathVariable @Positive Long eventId,
            @PathVariable @Positive Long userId) {
        return ResponseEntity.ok(eventService.cancelRsvp(eventId, userId));
    }
}
