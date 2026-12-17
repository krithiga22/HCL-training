package com.alumni.job.dto;

import com.alumni.job.entity.EmploymentType;
import com.alumni.job.entity.Job;
import com.alumni.job.entity.JobStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Job posting details with total application count")
public record JobResponse(
        Long id,
        Long postedByUserId,
        String postedByName,
        String title,
        String company,
        String location,
        String description,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        boolean referralAvailable,
        LocalDate expiresAt,
        JobStatus status,
        EmploymentType employmentType,
        long applicationCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static JobResponse from(Job job, long applicationCount) {
        return new JobResponse(
                job.getId(),
                job.getPostedBy().getId(),
                job.getPostedBy().getFullName(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getDescription(),
                job.getMinSalary(),
                job.getMaxSalary(),
                job.isReferralAvailable(),
                job.getExpiresAt(),
                job.getStatus(),
                job.getEmploymentType(),
                applicationCount,
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
