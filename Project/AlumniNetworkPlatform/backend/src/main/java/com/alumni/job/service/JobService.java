package com.alumni.job.service;

import com.alumni.common.response.PageResponse;
import com.alumni.job.dto.ApplyJobRequest;
import com.alumni.job.dto.CreateJobRequest;
import com.alumni.job.dto.CreateReferralRequest;
import com.alumni.job.dto.JobActorRequest;
import com.alumni.job.dto.JobApplicationResponse;
import com.alumni.job.dto.JobResponse;
import com.alumni.job.dto.ReferralResponse;
import com.alumni.job.dto.UpdateApplicationStatusRequest;
import com.alumni.job.dto.UpdateJobRequest;
import com.alumni.job.dto.UpdateReferralStatusRequest;
import com.alumni.job.entity.EmploymentType;
import com.alumni.job.entity.JobStatus;

public interface JobService {

    JobResponse createJob(CreateJobRequest request);

    JobResponse getJobById(Long jobId);

    PageResponse<JobResponse> getActiveJobs(
            JobStatus status,
            EmploymentType employmentType,
            Boolean referralAvailable,
            String company,
            String location,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    JobResponse updateJob(Long jobId, UpdateJobRequest request);

    JobResponse closeJob(Long jobId, JobActorRequest request);

    void softDeleteJob(Long jobId);

    JobApplicationResponse applyForJob(Long jobId, ApplyJobRequest request);

    PageResponse<JobApplicationResponse> getJobApplications(
            Long jobId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PageResponse<JobApplicationResponse> getUserApplications(
            Long applicantId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    JobApplicationResponse updateApplicationStatus(
            Long jobId,
            Long applicationId,
            UpdateApplicationStatusRequest request
    );

    ReferralResponse requestReferral(Long jobId, CreateReferralRequest request);

    PageResponse<ReferralResponse> getJobReferrals(
            Long jobId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PageResponse<ReferralResponse> getAlumniReferrals(
            Long alumniId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    ReferralResponse updateReferralStatus(Long referralId, UpdateReferralStatusRequest request);
}
