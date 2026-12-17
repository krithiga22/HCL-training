package com.alumni.user.dto;

import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.Role;
import com.alumni.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Schema(description = "Public user account details (never exposes passwordHash)")
public record UserResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Arun Kumar") String fullName,
        @Schema(example = "arun.kumar@alumni.edu") String email,
        @Schema(example = "ACTIVE") AccountStatus accountStatus,
        @Schema(example = "true") boolean enabled,
        @Schema(example = "[\"ALUMNI\"]") Set<String> roles,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserResponse from(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAccountStatus(),
                user.isEnabled(),
                roleNames,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
