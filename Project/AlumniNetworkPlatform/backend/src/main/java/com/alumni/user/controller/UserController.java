package com.alumni.user.controller;

import com.alumni.common.response.PageResponse;
import com.alumni.user.dto.AlumniVerificationResponse;
import com.alumni.user.dto.AssignRoleRequest;
import com.alumni.user.dto.RegisterUserRequest;
import com.alumni.user.dto.ReviewVerificationRequest;
import com.alumni.user.dto.SubmitVerificationRequest;
import com.alumni.user.dto.UpdateUserRequest;
import com.alumni.user.dto.UserResponse;
import com.alumni.user.service.UserService;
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
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "User registration, CRUD, soft delete, role assignment, and alumni verification")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Register a new Student or Alumni user", description = "Hashes password with BCrypt and rejects privileged roles.")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "User registered"),
            @ApiResponse(responseCode = "400", description = "Validation or business error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Privileged role forbidden during public registration", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Email already registered", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerUser(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get active users", description = "Lists non-deleted users with pagination and allowlisted sorting.")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Users page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<PageResponse<UserResponse>> getAllActiveUsers(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, fullName, email, accountStatus, createdAt)", example = "id") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (ASC or DESC)", example = "ASC") @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(userService.getAllActiveUsers(page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an active user by ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "User ID", example = "1") @PathVariable @Positive Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an active user's details")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Email already in use", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "User ID", example = "1") @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a user by ID", description = "Marks is_deleted=true, enabled=false, and sets deleted_at without removing the row.")
    @ApiResponses({ @ApiResponse(responseCode = "204", description = "User soft-deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<Void> softDeleteUser(
            @Parameter(description = "User ID", example = "1") @PathVariable @Positive Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/roles")
    @Operation(summary = "Assign a role to a user (requires ADMIN actor)")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Role assigned"),
            @ApiResponse(responseCode = "400", description = "Validation or unknown role error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor does not hold ADMIN role", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<UserResponse> assignRole(
            @Parameter(description = "Target user ID", example = "2") @PathVariable @Positive Long id,
            @Valid @RequestBody AssignRoleRequest request) {
        return ResponseEntity.ok(userService.assignRole(id, request));
    }

    @PostMapping("/{id}/verification")
    @Operation(summary = "Submit alumni verification details")
    @ApiResponses({ @ApiResponse(responseCode = "201", description = "Verification submitted"),
            @ApiResponse(responseCode = "400", description = "Validation or business rule error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Verification already submitted", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<AlumniVerificationResponse> submitVerification(
            @Parameter(description = "Alumni user ID", example = "2") @PathVariable @Positive Long id,
            @Valid @RequestBody SubmitVerificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.submitVerification(id, request));
    }

    @GetMapping("/{id}/verification")
    @Operation(summary = "Get alumni verification details by user ID")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Verification returned"),
            @ApiResponse(responseCode = "404", description = "User or verification record not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<AlumniVerificationResponse> getVerificationByUserId(
            @Parameter(description = "User ID", example = "2") @PathVariable @Positive Long id) {
        return ResponseEntity.ok(userService.getVerificationByUserId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/verifications/pending")
    @Operation(summary = "List pending alumni verifications")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Pending verifications page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<PageResponse<AlumniVerificationResponse>> getPendingVerifications(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, graduationYear, department, createdAt)", example = "id") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (ASC or DESC)", example = "ASC") @RequestParam(defaultValue = "ASC") String sortDir) {
        return ResponseEntity.ok(userService.getPendingVerifications(page, size, sortBy, sortDir));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/verification")
    @Operation(summary = "Approve or reject an alumni verification (requires ADMIN)")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Verification reviewed"),
            @ApiResponse(responseCode = "400", description = "Invalid status or validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Actor does not hold ADMIN role", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "User or verification not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))) })
    public ResponseEntity<AlumniVerificationResponse> reviewVerification(
            @Parameter(description = "Alumni user ID", example = "2") @PathVariable @Positive Long id,
            @Valid @RequestBody ReviewVerificationRequest request) {
        return ResponseEntity.ok(userService.reviewVerification(id, request));
    }
}
