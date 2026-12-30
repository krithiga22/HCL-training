package com.alumni.mentorship.dto;

import com.alumni.mentorship.entity.MentorshipStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateMentorshipStatusRequest(
        @Schema(example = "ACCEPTED") @NotNull(message = "Mentorship status is required") MentorshipStatus status) {
}
