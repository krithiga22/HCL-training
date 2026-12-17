package com.alumni.notification.service;

import com.alumni.common.response.PageResponse;
import com.alumni.notification.dto.CreateNotificationRequest;
import com.alumni.notification.dto.NotificationResponse;
import com.alumni.notification.dto.UnreadCountResponse;
import com.alumni.notification.dto.UpdateNotificationRequest;

public interface NotificationService {

    NotificationResponse createNotification(CreateNotificationRequest request);

    NotificationResponse getNotificationById(Long notificationId);

    PageResponse<NotificationResponse> getUserNotifications(
            Long recipientId,
            Boolean isRead,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    UnreadCountResponse getUnreadCount(Long recipientId);

    NotificationResponse updateNotification(Long notificationId, UpdateNotificationRequest request);

    NotificationResponse markAsRead(Long notificationId, boolean read);

    int markAllAsRead(Long recipientId);

    void softDeleteNotification(Long notificationId);
}
