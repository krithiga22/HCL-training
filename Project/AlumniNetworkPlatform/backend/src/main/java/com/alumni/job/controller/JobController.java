package com.alumni.job.controller;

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
import com.alumni.job.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Job Management", description = "Job postings, search/filtering, job applications, and alumni referral workflows")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    @Operation(summary = "Create a new job posting", description = "Restricted to ACTIVE ALUMNI or ADMIN users; validates salary bounds and expiration date.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Job posting created"),
            @ApiResponse(responseCode = "400", description = "Validation, salary range, or expiration date error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Poster is not ALUMNI or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active poster user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request));
    }

    @GetMapping
    @Operation(summary = "Search active job postings", description = "Filters by status, employmentType, referralAvailable, company, and location.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Jobs page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<JobResponse>> getActiveJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(required = false) Boolean referralAvailable,
            @Parameter(description = "Company substring filter", example = "HCL") @RequestParam(required = false) String company,
            @Parameter(description = "Location substring filter", example = "Chennai") @RequestParam(required = false) String location,
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, title, company, minSalary, maxSalary, expiresAt, createdAt)", example = "id") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (ASC or DESC)", example = "DESC") @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(jobService.getActiveJobs(
                status, employmentType, referralAvailable, company, location, page, size, sortBy, sortDir
        ));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "Get an active job posting by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Job found"),
            @ApiResponse(responseCode = "404", description = "Active job not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobResponse> getJobById(@PathVariable @Positive Long jobId) {
        return ResponseEntity.ok(jobService.getJobById(jobId));
    }

    @PutMapping("/{jobId}")
    @Operation(summary = "Update an active job posting")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Job updated"),
            @ApiResponse(responseCode = "400", description = "Validation, salary range, or expiration error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active job not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable @Positive Long jobId,
            @Valid @RequestBody UpdateJobRequest request) {
        return ResponseEntity.ok(jobService.updateJob(jobId, request));
    }

    @PatchMapping("/{jobId}/close")
    @Operation(summary = "Close an open job posting")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Job closed"),
            @ApiResponse(responseCode = "400", description = "Job is already closed", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor is not job poster or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Job or actor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobResponse> closeJob(
            @PathVariable @Positive Long jobId,
            @Valid @RequestBody JobActorRequest request) {
        return ResponseEntity.ok(jobService.closeJob(jobId, request));
    }

    @DeleteMapping("/{jobId}")
    @Operation(summary = "Soft delete a job posting")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Job soft-deleted"),
            @ApiResponse(responseCode = "404", description = "Active job not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> softDeleteJob(@PathVariable @Positive Long jobId) {
        jobService.softDeleteJob(jobId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{jobId}/applications")
    @Operation(summary = "Apply for an open job posting")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Application submitted"),
            @ApiResponse(responseCode = "400", description = "Validation, closed/expired job, or self-application error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Job or applicant not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Applicant already applied for this job", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobApplicationResponse> applyForJob(
            @PathVariable @Positive Long jobId,
            @Valid @RequestBody ApplyJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.applyForJob(jobId, request));
    }

    @GetMapping("/{jobId}/applications")
    @Operation(summary = "List applications submitted for a job")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Applications page returned"),
            @ApiResponse(responseCode = "404", description = "Active job not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<JobApplicationResponse>> getJobApplications(
            @PathVariable @Positive Long jobId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(jobService.getJobApplications(jobId, page, size, sortBy, sortDir));
    }

    @GetMapping("/applications/user/{applicantId}")
    @Operation(summary = "List active-job applications submitted by a user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User applications page returned"),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<JobApplicationResponse>> getUserApplications(
            @PathVariable @Positive Long applicantId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(jobService.getUserApplications(applicantId, page, size, sortBy, sortDir));
    }

    @PatchMapping("/{jobId}/applications/{applicationId}/status")
    @Operation(summary = "Update a job application status", description = "Poster/ADMIN can SHORTLISTED or REJECTED; applicant can WITHDRAWN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status transition", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor not authorized for status update", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Job, application, or actor not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            @PathVariable @Positive Long jobId,
            @PathVariable @Positive Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return ResponseEntity.ok(jobService.updateApplicationStatus(jobId, applicationId, request));
    }

    @PostMapping("/{jobId}/referrals")
    @Operation(summary = "Request an alumni referral for an open job")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Referral request created"),
            @ApiResponse(responseCode = "400", description = "Referrals disabled, non-alumni referrer, or self-referral", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Job, requester, or alumni not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Referral request already exists for user and job", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ReferralResponse> requestReferral(
            @PathVariable @Positive Long jobId,
            @Valid @RequestBody CreateReferralRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.requestReferral(jobId, request));
    }

    @GetMapping("/{jobId}/referrals")
    @Operation(summary = "List referral requests for a job")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Job referrals page returned"),
            @ApiResponse(responseCode = "404", description = "Active job not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<ReferralResponse>> getJobReferrals(
            @PathVariable @Positive Long jobId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(jobService.getJobReferrals(jobId, page, size, sortBy, sortDir));
    }

    @GetMapping("/referrals/alumni/{alumniId}")
    @Operation(summary = "List referral requests assigned to an alumni")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Alumni referrals page returned"),
            @ApiResponse(responseCode = "404", description = "Active alumni user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<ReferralResponse>> getAlumniReferrals(
            @PathVariable @Positive Long alumniId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(jobService.getAlumniReferrals(alumniId, page, size, sortBy, sortDir));
    }

    @PatchMapping("/referrals/{referralId}/status")
    @Operation(summary = "Approve or decline a referral request")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Referral status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status transition", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor is not assigned alumni or ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Referral request not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<ReferralResponse> updateReferralStatus(
            @PathVariable @Positive Long referralId,
            @Valid @RequestBody UpdateReferralStatusRequest request) {
        return ResponseEntity.ok(jobService.updateReferralStatus(referralId, request));
    }
}
