package com.alumni.event.service;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.common.exception.DuplicateResourceException;
import com.alumni.common.exception.ForbiddenOperationException;
import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
import com.alumni.event.dto.CreateEventRequest;
import com.alumni.event.dto.EventActorRequest;
import com.alumni.event.dto.EventResponse;
import com.alumni.event.dto.EventReviewResponse;
import com.alumni.event.dto.EventRsvpRequest;
import com.alumni.event.dto.EventRsvpResponse;
import com.alumni.event.dto.SubmitEventReviewRequest;
import com.alumni.event.dto.UpdateEventRequest;
import com.alumni.event.entity.Event;
import com.alumni.event.entity.EventReview;
import com.alumni.event.entity.EventRsvp;
import com.alumni.event.entity.EventStatus;
import com.alumni.event.entity.ReviewDecision;
import com.alumni.event.entity.RsvpStatus;
import com.alumni.event.repository.EventRepository;
import com.alumni.event.repository.EventReviewRepository;
import com.alumni.event.repository.EventRsvpRepository;
import com.alumni.security.CurrentUserService;
import com.alumni.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Event lifecycle, reviewer workflow, and capacity-safe RSVP management. Refactored to derive identity strictly from
 * SecurityContext and isolate workflow guards.
 */
@Service
public class EventServiceImpl implements EventService {

    private static final Logger log = LoggerFactory.getLogger(EventServiceImpl.class);
    private static final Set<String> EVENT_SORT_FIELDS = Set.of("id", "title", "eventDate", "capacity", "status",
            "createdAt");
    private static final Set<String> RSVP_SORT_FIELDS = Set.of("id", "registeredAt", "status");

    private final EventRepository eventRepository;
    private final EventReviewRepository eventReviewRepository;
    private final EventRsvpRepository eventRsvpRepository;
    private final CurrentUserService currentUserService;

    public EventServiceImpl(EventRepository eventRepository, EventReviewRepository eventReviewRepository,
            EventRsvpRepository eventRsvpRepository, CurrentUserService currentUserService) {
        this.eventRepository = eventRepository;
        this.eventReviewRepository = eventReviewRepository;
        this.eventRsvpRepository = eventRsvpRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {
        User creator = currentUserService.requireActiveAccountUser();
        currentUserService.requireOwnerOrAdmin(request.createdByUserId(), "create an event for another user");
        ensureFutureDate(request.eventDate());

        Event event = new Event();
        event.setCreatedBy(creator);
        applyEventDetails(event, request.title(), request.description(), request.eventDate(), request.location(),
                request.capacity());
        event.setStatus(EventStatus.DRAFT);

        Event saved = eventRepository.save(event);
        log.info("Created draft event id={} by userId={}", saved.getId(), creator.getId());
        return EventResponse.from(saved, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId) {
        Event event = requireActiveEvent(eventId);
        return toEventResponse(event);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventResponse> getActiveEvents(EventStatus status, String location, int page, int size,
            String sortBy, String sortDir) {
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "eventDate", EVENT_SORT_FIELDS);
        Page<Event> eventPage = eventRepository.searchActiveEvents(status, TextUtils.trimToNull(location), pageable);
        if (eventPage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        List<Long> eventIds = eventPage.getContent().stream().map(Event::getId).toList();
        Map<Long, Long> confirmedCounts = PaginationUtils
                .toCountMap(eventRsvpRepository.countGroupedByEventIdsAndStatus(eventIds, RsvpStatus.CONFIRMED));

        return PageResponse.from(
                eventPage.map(event -> EventResponse.from(event, confirmedCounts.getOrDefault(event.getId(), 0L))));
    }

    @Override
    @Transactional
    public EventResponse updateEvent(Long eventId, UpdateEventRequest request) {
        Event event = requireActiveEvent(eventId);
        User actor = currentUserService.requireActiveAccountUser();
        ensureCreatorOrAdmin(event, actor, "update this event");
        requireEditableStatus(event, "edited");
        ensureFutureDate(request.eventDate());

        long confirmed = countConfirmedRsvps(event.getId());
        if (request.capacity() < confirmed) {
            throw new BusinessRuleException(
                    "Capacity cannot be less than existing confirmed RSVPs (" + confirmed + ")");
        }

        applyEventDetails(event, request.title(), request.description(), request.eventDate(), request.location(),
                request.capacity());
        Event updated = eventRepository.save(event);
        log.info("Updated event id={} by userId={}", updated.getId(), actor.getId());
        return EventResponse.from(updated, confirmed);
    }

    @Override
    @Transactional
    public void softDeleteEvent(Long eventId) {
        Event event = requireActiveEvent(eventId);
        User actor = currentUserService.requireActiveAccountUser();
        ensureCreatorOrAdmin(event, actor, "delete this event");
        event.softDelete();
        eventRepository.save(event);
        log.info("Soft-deleted event id={} by userId={}", eventId, actor.getId());
    }

    @Override
    @Transactional
    public EventResponse submitForReview(Long eventId, EventActorRequest request) {
        Event event = requireActiveEvent(eventId);
        User actor = currentUserService.requireActiveAccountUser();
        ensureCreatorOrAdmin(event, actor, "submit this event for review");
        requireEditableStatus(event, "submitted for review");
        ensureFutureDate(event.getEventDate());

        event.setStatus(EventStatus.PENDING_REVIEW);
        Event saved = eventRepository.save(event);
        log.info("Submitted event id={} for review by actorId={}", eventId, actor.getId());
        return toEventResponse(saved);
    }

    @Override
    @Transactional
    public EventReviewResponse reviewEvent(Long eventId, SubmitEventReviewRequest request) {
        Event event = requireActiveEvent(eventId);
        User reviewer = currentUserService.requireActiveAccountUser();
        String comments = validateReviewSubmission(event, reviewer, request);

        EventReview review = new EventReview();
        review.setEvent(event);
        review.setReviewer(reviewer);
        review.setDecision(request.decision());
        review.setComments(comments);
        review.setReviewedAt(Instant.now());

        event.setStatus(mapDecisionToEventStatus(request.decision()));
        eventRepository.save(event);
        EventReview savedReview = eventReviewRepository.save(review);
        log.info("Reviewer id={} reviewed event id={} with decision={}", reviewer.getId(), eventId, request.decision());
        return EventReviewResponse.from(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventReviewResponse> getEventReviews(Long eventId) {
        requireActiveEvent(eventId);
        return eventReviewRepository.findAllByEventIdWithReviewer(eventId).stream().map(EventReviewResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public EventResponse publishEvent(Long eventId, EventActorRequest request) {
        Event event = requireActiveEvent(eventId);
        User actor = currentUserService.requireActiveAccountUser();
        ensureCreatorOrAdmin(event, actor, "publish this event");

        if (event.getStatus() != EventStatus.APPROVED) {
            throw new BusinessRuleException("Only APPROVED events can be published");
        }
        ensureFutureDate(event.getEventDate());

        event.setStatus(EventStatus.PUBLISHED);
        Event saved = eventRepository.save(event);
        log.info("Published event id={} by actorId={}", eventId, actor.getId());
        return toEventResponse(saved);
    }

    @Override
    @Transactional
    public EventResponse cancelEvent(Long eventId, EventActorRequest request) {
        Event event = requireActiveEvent(eventId);
        User actor = currentUserService.requireActiveAccountUser();
        ensureCreatorOrAdmin(event, actor, "cancel this event");

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.REJECTED) {
            throw new BusinessRuleException("Event is already " + event.getStatus());
        }

        event.setStatus(EventStatus.CANCELLED);
        Event saved = eventRepository.save(event);
        log.info("Cancelled event id={} by actorId={}", eventId, actor.getId());
        return toEventResponse(saved);
    }

    @Override
    @Transactional
    public EventRsvpResponse rsvpForEvent(Long eventId, EventRsvpRequest request) {
        User user = currentUserService.requireActiveAccountUser();
        currentUserService.requireOwnerOrAdmin(request.userId(), "RSVP on behalf of another user");

        Event event = eventRepository.findActiveByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Active event not found with id: " + eventId));
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new BusinessRuleException("RSVPs are only open for PUBLISHED events");
        }
        ensureFutureDate(event.getEventDate());

        EventRsvp rsvp = eventRsvpRepository.findByEventIdAndUserId(eventId, user.getId()).orElse(null);
        if (rsvp != null && rsvp.getStatus() == RsvpStatus.CONFIRMED) {
            throw new DuplicateResourceException("User id=" + user.getId() + " already has a confirmed RSVP");
        }
        if (countConfirmedRsvps(eventId) >= event.getCapacity()) {
            throw new BusinessRuleException("Event has reached full capacity (" + event.getCapacity() + ")");
        }

        if (rsvp == null) {
            rsvp = new EventRsvp();
            rsvp.setEvent(event);
            rsvp.setUser(user);
        }
        rsvp.setStatus(RsvpStatus.CONFIRMED);
        rsvp.setRegisteredAt(Instant.now());

        EventRsvp saved = eventRsvpRepository.save(rsvp);
        log.info("User id={} confirmed RSVP for event id={}", user.getId(), eventId);
        return EventRsvpResponse.from(saved);
    }

    @Override
    @Transactional
    public EventRsvpResponse cancelRsvp(Long eventId, Long userId) {
        currentUserService.requireOwnerOrAdmin(userId, "cancel another user's RSVP");
        requireActiveEvent(eventId);
        EventRsvp rsvp = eventRsvpRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RSVP not found for event id=" + eventId + " and user id=" + userId));

        if (rsvp.getStatus() == RsvpStatus.CANCELLED) {
            throw new BusinessRuleException("RSVP is already cancelled");
        }

        rsvp.setStatus(RsvpStatus.CANCELLED);
        EventRsvp saved = eventRsvpRepository.save(rsvp);
        log.info("Cancelled RSVP for user id={} on event id={}", userId, eventId);
        return EventRsvpResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EventRsvpResponse> getEventRsvps(Long eventId, RsvpStatus status, int page, int size,
            String sortBy, String sortDir) {
        Event event = requireActiveEvent(eventId);
        User current = currentUserService.requireCurrentUser();
        boolean isCreator = event.getCreatedBy().getId().equals(current.getId());
        if (!isCreator && !current.hasRole("ADMIN") && !current.hasRole("EVENT_REVIEWER")) {
            throw new ForbiddenOperationException("Only the event creator, EVENT_REVIEWER, or ADMIN can view RSVPs");
        }
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "registeredAt",
                RSVP_SORT_FIELDS);
        return PageResponse.from(eventRsvpRepository.findPageByEventIdAndStatusWithUser(eventId, status, pageable)
                .map(EventRsvpResponse::from));
    }

    private Event requireActiveEvent(Long eventId) {
        return eventRepository.findActiveByIdWithCreator(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Active event not found with id: " + eventId));
    }

    private long countConfirmedRsvps(Long eventId) {
        return eventRsvpRepository.countByEventIdAndStatus(eventId, RsvpStatus.CONFIRMED);
    }

    private EventResponse toEventResponse(Event event) {
        return EventResponse.from(event, countConfirmedRsvps(event.getId()));
    }

    private void applyEventDetails(Event event, String title, String description, Instant eventDate, String location,
            Integer capacity) {
        event.setTitle(title.trim());
        event.setDescription(TextUtils.trimToNull(description));
        event.setEventDate(eventDate);
        event.setLocation(location.trim());
        event.setCapacity(capacity);
    }

    private void requireEditableStatus(Event event, String actionVerb) {
        if (event.getStatus() != EventStatus.DRAFT && event.getStatus() != EventStatus.CHANGES_REQUESTED) {
            throw new BusinessRuleException("Only DRAFT or CHANGES_REQUESTED events can be " + actionVerb
                    + "; current status is " + event.getStatus());
        }
    }

    private String validateReviewSubmission(Event event, User reviewer, SubmitEventReviewRequest request) {
        if (!reviewer.hasRole("EVENT_REVIEWER")) {
            throw new ForbiddenOperationException("Only users with EVENT_REVIEWER role can review events");
        }
        if (reviewer.getId().equals(event.getCreatedBy().getId())) {
            throw new ForbiddenOperationException("Event creators cannot review their own events");
        }
        if (event.getStatus() != EventStatus.PENDING_REVIEW) {
            throw new BusinessRuleException(
                    "Event must be in PENDING_REVIEW status before review; current status is " + event.getStatus());
        }
        String comments = TextUtils.trimToNull(request.comments());
        boolean commentsRequired = request.decision() == ReviewDecision.REJECTED
                || request.decision() == ReviewDecision.CHANGES_REQUESTED;
        if (commentsRequired && comments == null) {
            throw new BusinessRuleException("Review comments are required when rejecting or requesting changes");
        }
        return comments;
    }

    private void ensureCreatorOrAdmin(Event event, User actor, String action) {
        boolean isCreator = event.getCreatedBy().getId().equals(actor.getId());
        if (!isCreator && !actor.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("Only the event creator or an ADMIN can " + action);
        }
    }

    private void ensureFutureDate(Instant eventDate) {
        if (eventDate == null || !eventDate.isAfter(Instant.now())) {
            throw new BusinessRuleException("Event date must be in the future");
        }
    }

    private EventStatus mapDecisionToEventStatus(ReviewDecision decision) {
        return switch (decision) {
            case APPROVED -> EventStatus.APPROVED;
            case REJECTED -> EventStatus.REJECTED;
            case CHANGES_REQUESTED -> EventStatus.CHANGES_REQUESTED;
        };
    }
}
