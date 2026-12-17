package com.alumni.event.dto;

import com.alumni.event.entity.Event;
import com.alumni.event.entity.EventStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Event details with current confirmed RSVP and remaining seat counts")
public record EventResponse(
        Long id,
        Long createdByUserId,
        String createdByName,
        String title,
        String description,
        Instant eventDate,
        String location,
        Integer capacity,
        long confirmedRsvpCount,
        long remainingSeats,
        EventStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static EventResponse from(Event event, long confirmedRsvpCount) {
        long remaining = Math.max(0L, event.getCapacity() - confirmedRsvpCount);
        return new EventResponse(
                event.getId(),
                event.getCreatedBy().getId(),
                event.getCreatedBy().getFullName(),
                event.getTitle(),
                event.getDescription(),
                event.getEventDate(),
                event.getLocation(),
                event.getCapacity(),
                confirmedRsvpCount,
                remaining,
                event.getStatus(),
                event.getCreatedAt(),
                event.getUpdatedAt()
        );
    }
}
