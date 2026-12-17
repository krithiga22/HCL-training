package com.alumni.event.dto;

import com.alumni.event.entity.EventReview;
import com.alumni.event.entity.ReviewDecision;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Event reviewer audit record")
public record EventReviewResponse(
        Long id,
        Long eventId,
        Long reviewerId,
        String reviewerName,
        ReviewDecision decision,
        String comments,
        Instant reviewedAt
) {
    public static EventReviewResponse from(EventReview review) {
        return new EventReviewResponse(
                review.getId(),
                review.getEvent().getId(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getDecision(),
                review.getComments(),
                review.getReviewedAt()
        );
    }
}
