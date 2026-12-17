package com.alumni.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Unread active notification count for a user")
public record UnreadCountResponse(
        @Schema(example = "3") Long recipientId,
        @Schema(example = "2") long unreadCount
) {
}
