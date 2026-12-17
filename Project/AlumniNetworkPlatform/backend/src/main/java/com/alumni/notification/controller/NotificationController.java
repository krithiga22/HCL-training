package com.alumni.notification.controller;

import com.alumni.common.response.PageResponse;
import com.alumni.notification.dto.CreateNotificationRequest;
import com.alumni.notification.dto.NotificationResponse;
import com.alumni.notification.dto.UnreadCountResponse;
import com.alumni.notification.dto.UpdateNotificationRequest;
import com.alumni.notification.service.NotificationService;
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

import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notification Management", description = "In-application user notifications, read status, and soft deletion")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @Operation(summary = "Create an in-application notification")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Notification created"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active recipient user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.createNotification(request));
    }

    @GetMapping("/{notificationId}")
    @Operation(summary = "Get an active notification by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification found"),
            @ApiResponse(responseCode = "404", description = "Active notification not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable @Positive Long notificationId) {
        return ResponseEntity.ok(notificationService.getNotificationById(notificationId));
    }

    @GetMapping("/user/{recipientId}")
    @Operation(summary = "List active notifications for a user", description = "Supports optional isRead filter, pagination, and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notifications page returned"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sort parameter", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<NotificationResponse>> getUserNotifications(
            @PathVariable @Positive Long recipientId,
            @RequestParam(required = false) Boolean isRead,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort field (id, createdAt, isRead, type, title)", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(
                notificationService.getUserNotifications(recipientId, isRead, page, size, sortBy, sortDir)
        );
    }

    @GetMapping("/user/{recipientId}/unread-count")
    @Operation(summary = "Get unread notification count for a user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unread count returned"),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<UnreadCountResponse> getUnreadCount(@PathVariable @Positive Long recipientId) {
        return ResponseEntity.ok(notificationService.getUnreadCount(recipientId));
    }

    @PutMapping("/{notificationId}")
    @Operation(summary = "Update an active notification")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification updated"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Active notification not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<NotificationResponse> updateNotification(
            @PathVariable @Positive Long notificationId,
            @Valid @RequestBody UpdateNotificationRequest request) {
        return ResponseEntity.ok(notificationService.updateNotification(notificationId, request));
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark an active notification as read or unread")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification read flag updated"),
            @ApiResponse(responseCode = "404", description = "Active notification not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable @Positive Long notificationId,
            @RequestParam(defaultValue = "true") boolean read) {
        return ResponseEntity.ok(notificationService.markAsRead(notificationId, read));
    }

    @PatchMapping("/user/{recipientId}/read-all")
    @Operation(summary = "Mark all unread notifications for a user as read")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Updated count returned"),
            @ApiResponse(responseCode = "404", description = "Active user not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Map<String, Integer>> markAllAsRead(@PathVariable @Positive Long recipientId) {
        int updatedCount = notificationService.markAllAsRead(recipientId);
        return ResponseEntity.ok(Map.of("updatedCount", updatedCount));
    }

    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Soft delete a notification")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notification soft-deleted"),
            @ApiResponse(responseCode = "404", description = "Active notification not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> softDeleteNotification(@PathVariable @Positive Long notificationId) {
        notificationService.softDeleteNotification(notificationId);
        return ResponseEntity.noContent().build();
    }
}
