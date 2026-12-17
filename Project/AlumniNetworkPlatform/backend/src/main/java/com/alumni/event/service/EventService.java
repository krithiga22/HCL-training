package com.alumni.event.service;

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

import java.util.List;

public interface EventService {

    EventResponse createEvent(CreateEventRequest request);

    EventResponse getEventById(Long eventId);

    PageResponse<EventResponse> getActiveEvents(
            EventStatus status,
            String location,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    EventResponse updateEvent(Long eventId, UpdateEventRequest request);

    void softDeleteEvent(Long eventId);

    EventResponse submitForReview(Long eventId, EventActorRequest request);

    EventReviewResponse reviewEvent(Long eventId, SubmitEventReviewRequest request);

    List<EventReviewResponse> getEventReviews(Long eventId);

    EventResponse publishEvent(Long eventId, EventActorRequest request);

    EventResponse cancelEvent(Long eventId, EventActorRequest request);

    EventRsvpResponse rsvpForEvent(Long eventId, EventRsvpRequest request);

    EventRsvpResponse cancelRsvp(Long eventId, Long userId);

    PageResponse<EventRsvpResponse> getEventRsvps(
            Long eventId,
            RsvpStatus status,
            int page,
            int size,
            String sortBy,
            String sortDir
    );
}
