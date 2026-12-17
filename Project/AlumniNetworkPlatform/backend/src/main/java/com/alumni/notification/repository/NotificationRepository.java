package com.alumni.notification.repository;

import com.alumni.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
            SELECT n FROM Notification n
            JOIN FETCH n.recipient r
            WHERE n.id = :id AND n.isDeleted = false AND r.isDeleted = false
            """)
    Optional<Notification> findActiveByIdWithRecipient(@Param("id") Long id);

    @Query(
            value = """
                    SELECT n FROM Notification n
                    JOIN FETCH n.recipient r
                    WHERE r.id = :recipientId
                      AND r.isDeleted = false
                      AND n.isDeleted = false
                      AND (:isRead IS NULL OR n.isRead = :isRead)
                    """,
            countQuery = """
                    SELECT COUNT(n) FROM Notification n
                    JOIN n.recipient r
                    WHERE r.id = :recipientId
                      AND r.isDeleted = false
                      AND n.isDeleted = false
                      AND (:isRead IS NULL OR n.isRead = :isRead)
                    """
    )
    Page<Notification> findActiveByRecipient(
            @Param("recipientId") Long recipientId,
            @Param("isRead") Boolean isRead,
            Pageable pageable
    );

    long countByRecipientIdAndIsDeletedFalseAndIsReadFalse(Long recipientId);

    @Modifying
    @Query("""
            UPDATE Notification n
            SET n.isRead = true, n.updatedAt = :updatedAt
            WHERE n.recipient.id = :recipientId
              AND n.isDeleted = false
              AND n.isRead = false
            """)
    int markAllAsReadForRecipient(
            @Param("recipientId") Long recipientId,
            @Param("updatedAt") Instant updatedAt
    );
}
