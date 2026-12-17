package com.alumni.job.repository;

import com.alumni.job.entity.EmploymentType;
import com.alumni.job.entity.Job;
import com.alumni.job.entity.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("SELECT j FROM Job j JOIN FETCH j.postedBy u WHERE j.id = :id AND j.isDeleted = false AND u.isDeleted = false")
    Optional<Job> findActiveByIdWithPoster(@Param("id") Long id);

    @Query(
            value = """
                    SELECT j FROM Job j
                    JOIN FETCH j.postedBy u
                    WHERE j.isDeleted = false
                      AND u.isDeleted = false
                      AND (:status IS NULL OR j.status = :status)
                      AND (:employmentType IS NULL OR j.employmentType = :employmentType)
                      AND (:referralAvailable IS NULL OR j.referralAvailable = :referralAvailable)
                      AND (:company IS NULL OR LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%')))
                      AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(j) FROM Job j
                    JOIN j.postedBy u
                    WHERE j.isDeleted = false
                      AND u.isDeleted = false
                      AND (:status IS NULL OR j.status = :status)
                      AND (:employmentType IS NULL OR j.employmentType = :employmentType)
                      AND (:referralAvailable IS NULL OR j.referralAvailable = :referralAvailable)
                      AND (:company IS NULL OR LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%')))
                      AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
                    """
    )
    Page<Job> searchActiveJobs(
            @Param("status") JobStatus status,
            @Param("employmentType") EmploymentType employmentType,
            @Param("referralAvailable") Boolean referralAvailable,
            @Param("company") String company,
            @Param("location") String location,
            Pageable pageable
    );
}
