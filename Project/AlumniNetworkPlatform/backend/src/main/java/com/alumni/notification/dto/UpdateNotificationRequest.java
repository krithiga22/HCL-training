package com.alumni.notification.dto;

import com.alumni.notification.entity.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateNotificationRequest(
        @Schema(example = "EVENT_REMINDER")
        @NotNull(message = "Notification type is required")
        NotificationType type,

        @Schema(example = "Updated Event Reminder")
        @NotBlank(message = "Notification title is required")
        @Size(max = 180, message = "Title must not exceed 180 characters")
        String title,

        @Schema(example = "Your event starts tomorrow at 10:00 AM UTC.")
        @NotBlank(message = "Notification message is required")
        @Size(max = 1000, message = "Message must not exceed 1000 characters")
        String message,

        @Schema(example = "true")
        boolean read
) {
}
