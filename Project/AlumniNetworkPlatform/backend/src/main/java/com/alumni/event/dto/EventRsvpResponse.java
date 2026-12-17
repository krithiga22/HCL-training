package com.alumni.event.dto;

import com.alumni.event.entity.EventRsvp;
import com.alumni.event.entity.RsvpStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "User RSVP status for a published event")
public record EventRsvpResponse(
        Long id,
        Long eventId,
        Long userId,
        String userName,
        String userEmail,
        RsvpStatus status,
        Instant registeredAt
) {
    public static EventRsvpResponse from(EventRsvp rsvp) {
        return new EventRsvpResponse(
                rsvp.getId(),
                rsvp.getEvent().getId(),
                rsvp.getUser().getId(),
                rsvp.getUser().getFullName(),
                rsvp.getUser().getEmail(),
                rsvp.getStatus(),
                rsvp.getRegisteredAt()
        );
    }
}
