package com.alumni.notification.dto;

import com.alumni.notification.entity.Notification;
import com.alumni.notification.entity.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "In-application notification details")
public record NotificationResponse(
        Long id,
        Long recipientId,
        String recipientName,
        NotificationType type,
        String title,
        String message,
        boolean read,
        String referenceType,
        Long referenceId,
        Instant createdAt,
        Instant updatedAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getRecipient().getId(),
                notification.getRecipient().getFullName(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getReferenceType(),
                notification.getReferenceId(),
                notification.getCreatedAt(),
                notification.getUpdatedAt()
        );
    }
}
