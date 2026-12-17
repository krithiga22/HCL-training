package com.alumni.job.repository;

import com.alumni.job.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);

    long countByJobId(Long jobId);

    @Query("""
            SELECT a.job.id, COUNT(a)
            FROM JobApplication a
            WHERE a.job.id IN :jobIds
            GROUP BY a.job.id
            """)
    List<Object[]> countGroupedByJobIds(@Param("jobIds") Collection<Long> jobIds);

    Optional<JobApplication> findByIdAndJobId(Long id, Long jobId);

    @Query(
            value = """
                    SELECT a FROM JobApplication a
                    JOIN FETCH a.applicant u
                    JOIN FETCH a.job j
                    WHERE j.id = :jobId AND u.isDeleted = false
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM JobApplication a
                    JOIN a.applicant u
                    WHERE a.job.id = :jobId AND u.isDeleted = false
                    """
    )
    Page<JobApplication> findPageByJobIdWithDetails(@Param("jobId") Long jobId, Pageable pageable);

    @Query(
            value = """
                    SELECT a FROM JobApplication a
                    JOIN FETCH a.applicant u
                    JOIN FETCH a.job j
                    WHERE u.id = :applicantId AND j.isDeleted = false
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM JobApplication a
                    JOIN a.job j
                    WHERE a.applicant.id = :applicantId AND j.isDeleted = false
                    """
    )
    Page<JobApplication> findPageByApplicantIdWithDetails(@Param("applicantId") Long applicantId, Pageable pageable);
}
