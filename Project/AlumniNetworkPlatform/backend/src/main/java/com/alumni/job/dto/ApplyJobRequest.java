package com.alumni.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ApplyJobRequest(
        @Schema(example = "3")
        @NotNull(message = "Applicant user ID is required")
        Long applicantId,

        @Schema(example = "https://drive.google.com/file/d/resume-sample")
        @Size(max = 500, message = "Resume URL must not exceed 500 characters")
        @Pattern(regexp = "^$|^https?://.+", message = "Resume URL must start with http:// or https://")
        String resumeUrl,

        @Schema(example = "Excited to contribute my Spring Boot project experience.")
        @Size(max = 1000, message = "Cover note must not exceed 1000 characters")
        String coverNote
) {
}
