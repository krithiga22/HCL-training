package com.alumni.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateEventRequest(
        @Schema(example = "Annual Alumni Tech Meetup 2026 - Updated")
        @NotBlank(message = "Event title is required")
        @Size(max = 180, message = "Title must not exceed 180 characters")
        String title,

        @Schema(example = "Updated agenda with hands-on Spring Boot session.")
        @Size(max = 5000, message = "Description must not exceed 5000 characters")
        String description,

        @Schema(example = "2027-02-20T10:00:00Z")
        @NotNull(message = "Event date is required")
        @Future(message = "Event date must be in the future")
        Instant eventDate,

        @Schema(example = "Seminar Hall B")
        @NotBlank(message = "Location is required")
        @Size(max = 200, message = "Location must not exceed 200 characters")
        String location,

        @Schema(example = "200")
        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than zero")
        Integer capacity
) {
}
