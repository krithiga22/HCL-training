package com.alumni.event.repository;

import com.alumni.event.entity.EventRsvp;
import com.alumni.event.entity.RsvpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EventRsvpRepository extends JpaRepository<EventRsvp, Long> {

    Optional<EventRsvp> findByEventIdAndUserId(Long eventId, Long userId);

    long countByEventIdAndStatus(Long eventId, RsvpStatus status);

    @Query("""
            SELECT r.event.id, COUNT(r)
            FROM EventRsvp r
            WHERE r.event.id IN :eventIds AND r.status = :status
            GROUP BY r.event.id
            """)
    List<Object[]> countGroupedByEventIdsAndStatus(
            @Param("eventIds") Collection<Long> eventIds,
            @Param("status") RsvpStatus status
    );

    @Query(
            value = """
                    SELECT r FROM EventRsvp r
                    JOIN FETCH r.user u
                    WHERE r.event.id = :eventId
                      AND u.isDeleted = false
                      AND (:status IS NULL OR r.status = :status)
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM EventRsvp r
                    JOIN r.user u
                    WHERE r.event.id = :eventId
                      AND u.isDeleted = false
                      AND (:status IS NULL OR r.status = :status)
                    """
    )
    Page<EventRsvp> findPageByEventIdAndStatusWithUser(
            @Param("eventId") Long eventId,
            @Param("status") RsvpStatus status,
            Pageable pageable
    );
}
