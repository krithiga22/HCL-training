package com.alumni.job.repository;

import com.alumni.job.entity.ReferralRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReferralRequestRepository extends JpaRepository<ReferralRequest, Long> {

    boolean existsByJobIdAndRequesterId(Long jobId, Long requesterId);

    @Query(
            value = """
                    SELECT r FROM ReferralRequest r
                    JOIN FETCH r.job j
                    JOIN FETCH r.requester req
                    JOIN FETCH r.alumni al
                    WHERE j.id = :jobId AND req.isDeleted = false AND al.isDeleted = false
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM ReferralRequest r
                    JOIN r.requester req
                    JOIN r.alumni al
                    WHERE r.job.id = :jobId AND req.isDeleted = false AND al.isDeleted = false
                    """
    )
    Page<ReferralRequest> findPageByJobIdWithDetails(@Param("jobId") Long jobId, Pageable pageable);

    @Query(
            value = """
                    SELECT r FROM ReferralRequest r
                    JOIN FETCH r.job j
                    JOIN FETCH r.requester req
                    JOIN FETCH r.alumni al
                    WHERE al.id = :alumniId AND j.isDeleted = false AND req.isDeleted = false
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM ReferralRequest r
                    JOIN r.job j
                    JOIN r.requester req
                    WHERE r.alumni.id = :alumniId AND j.isDeleted = false AND req.isDeleted = false
                    """
    )
    Page<ReferralRequest> findPageByAlumniIdWithDetails(@Param("alumniId") Long alumniId, Pageable pageable);
}
