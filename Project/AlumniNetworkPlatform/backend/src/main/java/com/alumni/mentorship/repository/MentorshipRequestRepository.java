package com.alumni.mentorship.repository;

import com.alumni.mentorship.entity.MentorshipRequest;
import com.alumni.mentorship.entity.MentorshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MentorshipRequestRepository extends JpaRepository<MentorshipRequest, Long> {

    boolean existsByMentorIdAndStudentIdAndStatusIn(
            Long mentorId,
            Long studentId,
            Collection<MentorshipStatus> statuses
    );

    long countByMentorIdAndStatus(Long mentorId, MentorshipStatus status);

    @Query("""
            SELECT mr.mentor.id, COUNT(mr)
            FROM MentorshipRequest mr
            WHERE mr.mentor.id IN :mentorIds AND mr.status = :status
            GROUP BY mr.mentor.id
            """)
    List<Object[]> countGroupedByMentorIdsAndStatus(
            @Param("mentorIds") Collection<Long> mentorIds,
            @Param("status") MentorshipStatus status
    );

    @Query("""
            SELECT mr FROM MentorshipRequest mr
            JOIN FETCH mr.mentor m
            JOIN FETCH m.user mu
            JOIN FETCH mr.student su
            WHERE mr.id = :id AND m.isDeleted = false AND mu.isDeleted = false AND su.isDeleted = false
            """)
    Optional<MentorshipRequest> findByIdWithDetails(@Param("id") Long id);

    @Query(
            value = """
                    SELECT mr FROM MentorshipRequest mr
                    JOIN FETCH mr.mentor m
                    JOIN FETCH m.user mu
                    JOIN FETCH mr.student su
                    WHERE m.id = :mentorId
                      AND su.isDeleted = false
                      AND (:status IS NULL OR mr.status = :status)
                    """,
            countQuery = """
                    SELECT COUNT(mr) FROM MentorshipRequest mr
                    JOIN mr.student su
                    WHERE mr.mentor.id = :mentorId
                      AND su.isDeleted = false
                      AND (:status IS NULL OR mr.status = :status)
                    """
    )
    Page<MentorshipRequest> findPageByMentorIdAndStatusWithDetails(
            @Param("mentorId") Long mentorId,
            @Param("status") MentorshipStatus status,
            Pageable pageable
    );

    @Query(
            value = """
                    SELECT mr FROM MentorshipRequest mr
                    JOIN FETCH mr.mentor m
                    JOIN FETCH m.user mu
                    JOIN FETCH mr.student su
                    WHERE su.id = :studentId
                      AND m.isDeleted = false
                      AND mu.isDeleted = false
                      AND (:status IS NULL OR mr.status = :status)
                    """,
            countQuery = """
                    SELECT COUNT(mr) FROM MentorshipRequest mr
                    JOIN mr.mentor m
                    JOIN m.user mu
                    WHERE mr.student.id = :studentId
                      AND m.isDeleted = false
                      AND mu.isDeleted = false
                      AND (:status IS NULL OR mr.status = :status)
                    """
    )
    Page<MentorshipRequest> findPageByStudentIdAndStatusWithDetails(
            @Param("studentId") Long studentId,
            @Param("status") MentorshipStatus status,
            Pageable pageable
    );
}
