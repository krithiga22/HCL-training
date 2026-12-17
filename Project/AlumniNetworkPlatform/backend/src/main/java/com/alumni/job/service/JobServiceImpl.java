package com.alumni.job.service;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.common.exception.DuplicateResourceException;
import com.alumni.common.exception.ForbiddenOperationException;
import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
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
import com.alumni.job.entity.Job;
import com.alumni.job.entity.JobApplication;
import com.alumni.job.entity.JobApplicationStatus;
import com.alumni.job.entity.JobStatus;
import com.alumni.job.entity.ReferralRequest;
import com.alumni.job.entity.ReferralStatus;
import com.alumni.job.repository.JobApplicationRepository;
import com.alumni.job.repository.JobRepository;
import com.alumni.job.repository.ReferralRequestRepository;
import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.User;
import com.alumni.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class JobServiceImpl implements JobService {

    private static final Logger log = LoggerFactory.getLogger(JobServiceImpl.class);
    private static final Set<String> JOB_SORT_FIELDS = Set.of(
            "id", "title", "company", "minSalary", "maxSalary", "expiresAt", "createdAt"
    );
    private static final Set<String> APPLICATION_SORT_FIELDS = Set.of("id", "appliedAt", "status");
    private static final Set<String> REFERRAL_SORT_FIELDS = Set.of("id", "createdAt", "status");

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final ReferralRequestRepository referralRepository;
    private final UserRepository userRepository;

    public JobServiceImpl(
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository,
            ReferralRequestRepository referralRepository,
            UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.referralRepository = referralRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public JobResponse createJob(CreateJobRequest request) {
        User poster = requireActiveAccountUser(request.postedByUserId());
        if (!poster.hasRole("ALUMNI") && !poster.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("Only verified ALUMNI or ADMIN users can post jobs");
        }

        validateSalaryRange(request.minSalary(), request.maxSalary());
        validateExpirationDate(request.expiresAt());

        Job job = new Job();
        job.setPostedBy(poster);
        job.setTitle(request.title().trim());
        job.setCompany(request.company().trim());
        job.setLocation(request.location().trim());
        job.setDescription(request.description().trim());
        job.setMinSalary(request.minSalary());
        job.setMaxSalary(request.maxSalary());
        job.setReferralAvailable(request.referralAvailable());
        job.setExpiresAt(request.expiresAt());
        job.setEmploymentType(request.employmentType() != null ? request.employmentType() : EmploymentType.FULL_TIME);
        job.setStatus(JobStatus.OPEN);

        Job saved = jobRepository.save(job);
        log.info("Created job id={} by userId={}", saved.getId(), poster.getId());
        return JobResponse.from(saved, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long jobId) {
        Job job = requireActiveJob(jobId);
        long applications = applicationRepository.countByJobId(job.getId());
        return JobResponse.from(job, applications);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobResponse> getActiveJobs(
            JobStatus status,
            EmploymentType employmentType,
            Boolean referralAvailable,
            String company,
            String location,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, resolvedDir, "id", JOB_SORT_FIELDS);
        Page<Job> jobPage = jobRepository.searchActiveJobs(
                status,
                employmentType,
                referralAvailable,
                TextUtils.trimToNull(company),
                TextUtils.trimToNull(location),
                pageable
        );
        if (jobPage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        List<Long> jobIds = jobPage.getContent().stream().map(Job::getId).toList();
        Map<Long, Long> applicationCounts = PaginationUtils.toCountMap(
                applicationRepository.countGroupedByJobIds(jobIds)
        );

        Page<JobResponse> pageData = jobPage.map(
                job -> JobResponse.from(job, applicationCounts.getOrDefault(job.getId(), 0L))
        );
        return PageResponse.from(pageData);
    }

    @Override
    @Transactional
    public JobResponse updateJob(Long jobId, UpdateJobRequest request) {
        Job job = requireActiveJob(jobId);
        validateSalaryRange(request.minSalary(), request.maxSalary());
        validateExpirationDate(request.expiresAt());

        job.setTitle(request.title().trim());
        job.setCompany(request.company().trim());
        job.setLocation(request.location().trim());
        job.setDescription(request.description().trim());
        job.setMinSalary(request.minSalary());
        job.setMaxSalary(request.maxSalary());
        job.setReferralAvailable(request.referralAvailable());
        job.setExpiresAt(request.expiresAt());
        if (request.employmentType() != null) {
            job.setEmploymentType(request.employmentType());
        }

        Job updated = jobRepository.save(job);
        long applications = applicationRepository.countByJobId(updated.getId());
        log.info("Updated job id={}", updated.getId());
        return JobResponse.from(updated, applications);
    }

    @Override
    @Transactional
    public JobResponse closeJob(Long jobId, JobActorRequest request) {
        Job job = requireActiveJob(jobId);
        User actor = requireActiveAccountUser(request.actorUserId());
        ensurePosterOrAdmin(job, actor, "close this job");

        if (job.getStatus() == JobStatus.CLOSED) {
            throw new BusinessRuleException("Job is already closed");
        }

        job.setStatus(JobStatus.CLOSED);
        Job saved = jobRepository.save(job);
        long applications = applicationRepository.countByJobId(saved.getId());
        log.info("Closed job id={} by actorId={}", jobId, actor.getId());
        return JobResponse.from(saved, applications);
    }

    @Override
    @Transactional
    public void softDeleteJob(Long jobId) {
        Job job = requireActiveJob(jobId);
        job.softDelete();
        jobRepository.save(job);
        log.info("Soft-deleted job id={}", jobId);
    }

    @Override
    @Transactional
    public JobApplicationResponse applyForJob(Long jobId, ApplyJobRequest request) {
        Job job = requireOpenNonExpiredJob(jobId);
        User applicant = requireActiveAccountUser(request.applicantId());

        if (job.getPostedBy().getId().equals(applicant.getId())) {
            throw new BusinessRuleException("Job poster cannot apply to their own job posting");
        }
        if (applicationRepository.existsByJobIdAndApplicantId(jobId, applicant.getId())) {
            throw new DuplicateResourceException("Applicant has already applied for this job");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setResumeUrl(TextUtils.trimToNull(request.resumeUrl()));
        application.setCoverNote(TextUtils.trimToNull(request.coverNote()));
        application.setStatus(JobApplicationStatus.APPLIED);
        application.setAppliedAt(Instant.now());

        JobApplication saved = applicationRepository.save(application);
        log.info("User id={} applied to job id={}", applicant.getId(), jobId);
        return JobApplicationResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobApplicationResponse> getJobApplications(
            Long jobId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        requireActiveJob(jobId);
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(
                page, size, sortBy, resolvedDir, "appliedAt", APPLICATION_SORT_FIELDS
        );
        return PageResponse.from(
                applicationRepository.findPageByJobIdWithDetails(jobId, pageable)
                        .map(JobApplicationResponse::from)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobApplicationResponse> getUserApplications(
            Long applicantId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        requireActiveUser(applicantId);
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(
                page, size, sortBy, resolvedDir, "appliedAt", APPLICATION_SORT_FIELDS
        );
        return PageResponse.from(
                applicationRepository.findPageByApplicantIdWithDetails(applicantId, pageable)
                        .map(JobApplicationResponse::from)
        );
    }

    @Override
    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long jobId,
            Long applicationId,
            UpdateApplicationStatusRequest request) {
        Job job = requireActiveJob(jobId);
        User actor = requireActiveAccountUser(request.actorUserId());
        JobApplication application = applicationRepository.findByIdAndJobId(applicationId, jobId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application id=" + applicationId + " not found for job id=" + jobId
                ));

        if (request.status() == JobApplicationStatus.APPLIED) {
            throw new BusinessRuleException("Cannot transition application status back to APPLIED");
        }
        if (application.getStatus() == JobApplicationStatus.WITHDRAWN) {
            throw new BusinessRuleException("Withdrawn applications cannot be updated");
        }

        if (request.status() == JobApplicationStatus.WITHDRAWN) {
            if (!application.getApplicant().getId().equals(actor.getId())) {
                throw new ForbiddenOperationException("Only the applicant can withdraw their application");
            }
        } else {
            ensurePosterOrAdmin(job, actor, "update application status");
        }

        application.setStatus(request.status());
        JobApplication saved = applicationRepository.save(application);
        log.info("Updated application id={} status to {} by actorId={}",
                applicationId, request.status(), actor.getId());
        return JobApplicationResponse.from(saved);
    }

    @Override
    @Transactional
    public ReferralResponse requestReferral(Long jobId, CreateReferralRequest request) {
        Job job = requireOpenNonExpiredJob(jobId);
        if (!job.isReferralAvailable()) {
            throw new BusinessRuleException("Referrals are not enabled for this job posting");
        }

        User requester = requireActiveAccountUser(request.requesterId());
        User alumni = requireActiveAccountUser(request.alumniId());
        if (!alumni.hasRole("ALUMNI")) {
            throw new BusinessRuleException("Target referrer must have the ALUMNI role");
        }
        if (requester.getId().equals(alumni.getId())) {
            throw new BusinessRuleException("Users cannot request a referral from themselves");
        }
        if (referralRepository.existsByJobIdAndRequesterId(jobId, requester.getId())) {
            throw new DuplicateResourceException("Referral request already exists for this job and requester");
        }

        ReferralRequest referral = new ReferralRequest();
        referral.setJob(job);
        referral.setRequester(requester);
        referral.setAlumni(alumni);
        referral.setMessage(TextUtils.trimToNull(request.message()));
        referral.setStatus(ReferralStatus.PENDING);

        ReferralRequest saved = referralRepository.save(referral);
        log.info("Created referral id={} for jobId={} by requesterId={}",
                saved.getId(), jobId, requester.getId());
        return ReferralResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReferralResponse> getJobReferrals(
            Long jobId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        requireActiveJob(jobId);
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(
                page, size, sortBy, resolvedDir, "createdAt", REFERRAL_SORT_FIELDS
        );
        return PageResponse.from(
                referralRepository.findPageByJobIdWithDetails(jobId, pageable)
                        .map(ReferralResponse::from)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReferralResponse> getAlumniReferrals(
            Long alumniId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        requireActiveUser(alumniId);
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "DESC" : sortDir;
        Pageable pageable = PaginationUtils.buildPageable(
                page, size, sortBy, resolvedDir, "createdAt", REFERRAL_SORT_FIELDS
        );
        return PageResponse.from(
                referralRepository.findPageByAlumniIdWithDetails(alumniId, pageable)
                        .map(ReferralResponse::from)
        );
    }

    @Override
    @Transactional
    public ReferralResponse updateReferralStatus(Long referralId, UpdateReferralStatusRequest request) {
        ReferralRequest referral = referralRepository.findById(referralId)
                .orElseThrow(() -> new ResourceNotFoundException("Referral request not found with id: " + referralId));

        if (referral.getJob().isDeleted()) {
            throw new ResourceNotFoundException("Associated job is no longer active");
        }

        User actor = requireActiveAccountUser(request.actorUserId());
        boolean isAssignedAlumni = referral.getAlumni().getId().equals(actor.getId());
        if (!isAssignedAlumni && !actor.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("Only the assigned ALUMNI or an ADMIN can review this referral");
        }
        if (request.status() == ReferralStatus.PENDING) {
            throw new BusinessRuleException("Referral review status must be APPROVED or DECLINED");
        }
        if (referral.getStatus() != ReferralStatus.PENDING) {
            throw new BusinessRuleException("Referral has already been processed");
        }

        referral.setStatus(request.status());
        ReferralRequest saved = referralRepository.save(referral);
        log.info("Updated referral id={} status to {} by actorId={}",
                referralId, request.status(), actor.getId());
        return ReferralResponse.from(saved);
    }

    private Job requireActiveJob(Long jobId) {
        return jobRepository.findActiveByIdWithPoster(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Active job not found with id: " + jobId));
    }

    private Job requireOpenNonExpiredJob(Long jobId) {
        Job job = requireActiveJob(jobId);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new BusinessRuleException("Job is closed and no longer accepting submissions");
        }
        if (job.getExpiresAt() != null && job.getExpiresAt().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Job posting expired on " + job.getExpiresAt());
        }
        return job;
    }

    private User requireActiveUser(Long userId) {
        return userRepository.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
    }

    private User requireActiveAccountUser(Long userId) {
        User user = requireActiveUser(userId);
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "User account must be ACTIVE to perform job operations; current status is " + user.getAccountStatus()
            );
        }
        return user;
    }

    private void ensurePosterOrAdmin(Job job, User actor, String action) {
        boolean isPoster = job.getPostedBy().getId().equals(actor.getId());
        if (!isPoster && !actor.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("Only the job poster or an ADMIN can " + action);
        }
    }

    private void validateSalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        if (minSalary != null && minSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Minimum salary cannot be negative");
        }
        if (maxSalary != null && maxSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Maximum salary cannot be negative");
        }
        if (minSalary != null && maxSalary != null && maxSalary.compareTo(minSalary) < 0) {
            throw new BusinessRuleException("Maximum salary must be greater than or equal to minimum salary");
        }
    }

    private void validateExpirationDate(LocalDate expiresAt) {
        if (expiresAt != null && expiresAt.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Expiration date cannot be in the past");
        }
    }
}
