package com.alumni.notification.service;

import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
import com.alumni.notification.dto.CreateNotificationRequest;
import com.alumni.notification.dto.NotificationResponse;
import com.alumni.notification.dto.UnreadCountResponse;
import com.alumni.notification.dto.UpdateNotificationRequest;
import com.alumni.notification.entity.Notification;
import com.alumni.notification.repository.NotificationRepository;
import com.alumni.user.entity.User;
import com.alumni.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private static final Set<String> NOTIFICATION_SORT_FIELDS = Set.of(
            "id", "createdAt", "isRead", "type", "title"
    );

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public NotificationResponse createNotification(CreateNotificationRequest request) {
        User recipient = requireActiveUser(request.recipientId());

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(request.type());
        notification.setTitle(request.title().trim());
        notification.setMessage(request.message().trim());
        notification.setReferenceType(TextUtils.trimToNull(request.referenceType()));
        notification.setReferenceId(request.referenceId());
        notification.setRead(false);

        Notification saved = notificationRepository.save(notification);
        log.info("Created notification id={} for recipientId={}", saved.getId(), recipient.getId());
        return NotificationResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long notificationId) {
        Notification notification = requireActiveNotification(notificationId);
        return NotificationResponse.from(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(
            Long recipientId,
            Boolean isRead,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        requireActiveUser(recipientId);
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(
                page, size, sortBy, resolvedDir, "createdAt", NOTIFICATION_SORT_FIELDS
        );

        Page<NotificationResponse> pageData = notificationRepository
                .findActiveByRecipient(recipientId, isRead, pageable)
                .map(NotificationResponse::from);

        return PageResponse.from(pageData);
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(Long recipientId) {
        requireActiveUser(recipientId);
        long count = notificationRepository.countByRecipientIdAndIsDeletedFalseAndIsReadFalse(recipientId);
        return new UnreadCountResponse(recipientId, count);
    }

    @Override
    @Transactional
    public NotificationResponse updateNotification(Long notificationId, UpdateNotificationRequest request) {
        Notification notification = requireActiveNotification(notificationId);
        notification.setType(request.type());
        notification.setTitle(request.title().trim());
        notification.setMessage(request.message().trim());
        notification.setRead(request.read());

        Notification updated = notificationRepository.save(notification);
        log.info("Updated notification id={}", updated.getId());
        return NotificationResponse.from(updated);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, boolean read) {
        Notification notification = requireActiveNotification(notificationId);
        notification.setRead(read);

        Notification updated = notificationRepository.save(notification);
        log.info("Marked notification id={} read={}", notificationId, read);
        return NotificationResponse.from(updated);
    }

    @Override
    @Transactional
    public int markAllAsRead(Long recipientId) {
        requireActiveUser(recipientId);
        int updated = notificationRepository.markAllAsReadForRecipient(recipientId, Instant.now());
        log.info("Marked {} notifications as read for recipientId={}", updated, recipientId);
        return updated;
    }

    @Override
    @Transactional
    public void softDeleteNotification(Long notificationId) {
        Notification notification = requireActiveNotification(notificationId);
        notification.softDelete();
        notificationRepository.save(notification);
        log.info("Soft-deleted notification id={}", notificationId);
    }

    private Notification requireActiveNotification(Long notificationId) {
        return notificationRepository.findActiveByIdWithRecipient(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active notification not found with id: " + notificationId
                ));
    }

    private User requireActiveUser(Long userId) {
        return userRepository.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
    }
}
