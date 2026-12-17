package com.alumni.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateEventRequest(
        @Schema(example = "1")
        @NotNull(message = "Creator user ID is required")
        Long createdByUserId,

        @Schema(example = "Annual Alumni Tech Meetup 2026")
        @NotBlank(message = "Event title is required")
        @Size(max = 180, message = "Title must not exceed 180 characters")
        String title,

        @Schema(example = "Networking session and panel discussion on Java 21 and Cloud Architecture.")
        @Size(max = 5000, message = "Description must not exceed 5000 characters")
        String description,

        @Schema(example = "2027-02-15T10:00:00Z")
        @NotNull(message = "Event date is required")
        @Future(message = "Event date must be in the future")
        Instant eventDate,

        @Schema(example = "Main Auditorium, Chennai Campus")
        @NotBlank(message = "Location is required")
        @Size(max = 200, message = "Location must not exceed 200 characters")
        String location,

        @Schema(example = "150")
        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than zero")
        Integer capacity
) {
}
