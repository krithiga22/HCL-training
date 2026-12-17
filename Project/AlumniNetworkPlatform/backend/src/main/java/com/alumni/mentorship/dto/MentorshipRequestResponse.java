package com.alumni.mentorship.dto;

import com.alumni.mentorship.entity.MentorshipRequest;
import com.alumni.mentorship.entity.MentorshipStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Student mentorship request details and status")
public record MentorshipRequestResponse(
        Long id,
        Long mentorId,
        Long mentorUserId,
        String mentorName,
        Long studentId,
        String studentName,
        String topic,
        String message,
        MentorshipStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static MentorshipRequestResponse from(MentorshipRequest request) {
        return new MentorshipRequestResponse(
                request.getId(),
                request.getMentor().getId(),
                request.getMentor().getUser().getId(),
                request.getMentor().getUser().getFullName(),
                request.getStudent().getId(),
                request.getStudent().getFullName(),
                request.getTopic(),
                request.getMessage(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
