package com.alumni.notification.dto;

import com.alumni.notification.entity.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateNotificationRequest(
        @Schema(example = "3")
        @NotNull(message = "Recipient user ID is required")
        Long recipientId,

        @Schema(example = "MENTORSHIP_UPDATE")
        @NotNull(message = "Notification type is required")
        NotificationType type,

        @Schema(example = "Mentorship Request Accepted")
        @NotBlank(message = "Notification title is required")
        @Size(max = 180, message = "Title must not exceed 180 characters")
        String title,

        @Schema(example = "Deepak Mentor has accepted your mentorship request for Spring Boot Architecture.")
        @NotBlank(message = "Notification message is required")
        @Size(max = 1000, message = "Message must not exceed 1000 characters")
        String message,

        @Schema(example = "MENTORSHIP_REQUEST")
        @Size(max = 50, message = "Reference type must not exceed 50 characters")
        String referenceType,

        @Schema(example = "1")
        @Positive(message = "Reference ID must be positive")
        Long referenceId
) {
}
