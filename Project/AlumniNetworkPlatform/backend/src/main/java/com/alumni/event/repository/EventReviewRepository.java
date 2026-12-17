package com.alumni.event.repository;

import com.alumni.event.entity.EventReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventReviewRepository extends JpaRepository<EventReview, Long> {

    @Query("SELECT r FROM EventReview r JOIN FETCH r.reviewer WHERE r.event.id = :eventId ORDER BY r.reviewedAt DESC")
    List<EventReview> findAllByEventIdWithReviewer(@Param("eventId") Long eventId);
}
