package com.alumni.job.dto;

import com.alumni.job.entity.JobApplication;
import com.alumni.job.entity.JobApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Job application details and current status")
public record JobApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long applicantId,
        String applicantName,
        String applicantEmail,
        String resumeUrl,
        String coverNote,
        JobApplicationStatus status,
        Instant appliedAt
) {
    public static JobApplicationResponse from(JobApplication application) {
        return new JobApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getApplicant().getId(),
                application.getApplicant().getFullName(),
                application.getApplicant().getEmail(),
                application.getResumeUrl(),
                application.getCoverNote(),
                application.getStatus(),
                application.getAppliedAt()
        );
    }
}
