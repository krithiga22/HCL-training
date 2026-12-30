package com.alumni.job.dto;

import com.alumni.job.entity.JobApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateApplicationStatusRequest(
        @Schema(example = "SHORTLISTED") @NotNull(message = "Application status is required") JobApplicationStatus status) {
}
