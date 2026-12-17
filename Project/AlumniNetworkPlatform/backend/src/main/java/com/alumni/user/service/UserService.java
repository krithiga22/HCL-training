package com.alumni.user.service;

import com.alumni.common.response.PageResponse;
import com.alumni.user.dto.AlumniVerificationResponse;
import com.alumni.user.dto.AssignRoleRequest;
import com.alumni.user.dto.RegisterUserRequest;
import com.alumni.user.dto.ReviewVerificationRequest;
import com.alumni.user.dto.SubmitVerificationRequest;
import com.alumni.user.dto.UpdateUserRequest;
import com.alumni.user.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterUserRequest request);

    UserResponse getUserById(Long id);

    PageResponse<UserResponse> getAllActiveUsers(int page, int size, String sortBy, String sortDir);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void softDeleteUser(Long id);

    UserResponse assignRole(Long targetUserId, AssignRoleRequest request);

    AlumniVerificationResponse submitVerification(Long userId, SubmitVerificationRequest request);

    AlumniVerificationResponse getVerificationByUserId(Long userId);

    PageResponse<AlumniVerificationResponse> getPendingVerifications(int page, int size, String sortBy, String sortDir);

    AlumniVerificationResponse reviewVerification(Long userId, ReviewVerificationRequest request);
}
