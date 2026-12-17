package com.alumni.profile.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEducationRequest(
        @Schema(example = "Bannari Amman Institute of Technology")
        @NotBlank(message = "Institution is required")
        @Size(max = 180, message = "Institution must not exceed 180 characters")
        String institution,

        @Schema(example = "B.Tech")
        @NotBlank(message = "Degree is required")
        @Size(max = 100, message = "Degree must not exceed 100 characters")
        String degree,

        @Schema(example = "Information Technology")
        @Size(max = 120, message = "Field of study must not exceed 120 characters")
        String fieldOfStudy,

        @Schema(example = "2016")
        @Min(value = 1950, message = "Start year must be 1950 or later")
        @Max(value = 2100, message = "Start year must be 2100 or earlier")
        Integer startYear,

        @Schema(example = "2020")
        @Min(value = 1950, message = "End year must be 1950 or later")
        @Max(value = 2100, message = "End year must be 2100 or earlier")
        Integer endYear
) {
}
