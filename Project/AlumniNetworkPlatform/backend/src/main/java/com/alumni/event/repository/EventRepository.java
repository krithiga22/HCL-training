package com.alumni.event.repository;

import com.alumni.event.entity.Event;
import com.alumni.event.entity.EventStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e JOIN FETCH e.createdBy u WHERE e.id = :id AND e.isDeleted = false AND u.isDeleted = false")
    Optional<Event> findActiveByIdWithCreator(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e JOIN FETCH e.createdBy u WHERE e.id = :id AND e.isDeleted = false AND u.isDeleted = false")
    Optional<Event> findActiveByIdForUpdate(@Param("id") Long id);

    @Query(
            value = """
                    SELECT e FROM Event e
                    JOIN FETCH e.createdBy u
                    WHERE e.isDeleted = false
                      AND u.isDeleted = false
                      AND (:status IS NULL OR e.status = :status)
                      AND (:location IS NULL OR LOWER(e.location) LIKE LOWER(CONCAT('%', :location, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(e) FROM Event e
                    JOIN e.createdBy u
                    WHERE e.isDeleted = false
                      AND u.isDeleted = false
                      AND (:status IS NULL OR e.status = :status)
                      AND (:location IS NULL OR LOWER(e.location) LIKE LOWER(CONCAT('%', :location, '%')))
                    """
    )
    Page<Event> searchActiveEvents(
            @Param("status") EventStatus status,
            @Param("location") String location,
            Pageable pageable
    );
}
