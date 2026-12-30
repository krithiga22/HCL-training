package com.alumni.user.service;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.common.exception.DuplicateResourceException;
import com.alumni.common.exception.ForbiddenOperationException;
import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
import com.alumni.security.CurrentUserService;
import com.alumni.user.dto.AlumniVerificationResponse;
import com.alumni.user.dto.AssignRoleRequest;
import com.alumni.user.dto.RegisterUserRequest;
import com.alumni.user.dto.ReviewVerificationRequest;
import com.alumni.user.dto.SubmitVerificationRequest;
import com.alumni.user.dto.UpdateUserRequest;
import com.alumni.user.dto.UserResponse;
import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.AlumniVerification;
import com.alumni.user.entity.Role;
import com.alumni.user.entity.User;
import com.alumni.user.entity.VerificationStatus;
import com.alumni.user.repository.AlumniVerificationRepository;
import com.alumni.user.repository.RoleRepository;
import com.alumni.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final Set<String> PUBLIC_REGISTRATION_ROLES = Set.of("STUDENT", "ALUMNI");
    private static final Set<String> PRIVILEGED_ROLES = Set.of("ADMIN", "EVENT_REVIEWER");
    private static final Set<String> USER_SORT_FIELDS = Set.of("id", "fullName", "email", "accountStatus", "createdAt");
    private static final Set<String> VERIFICATION_SORT_FIELDS = Set.of("id", "graduationYear", "department",
            "createdAt");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AlumniVerificationRepository verificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
            AlumniVerificationRepository verificationRepository, PasswordEncoder passwordEncoder,
            CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.verificationRepository = verificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public UserResponse registerUser(RegisterUserRequest request) {
        String normalizedEmail = TextUtils.normalizeEmail(request.email());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' already exists");
        }

        String requestedRole = request.role().trim().toUpperCase();
        if (PRIVILEGED_ROLES.contains(requestedRole)) {
            throw new ForbiddenOperationException("Privileged roles cannot be assigned during public registration");
        }
        if (!PUBLIC_REGISTRATION_ROLES.contains(requestedRole)) {
            throw new BusinessRuleException("Unsupported registration role. Allowed roles: STUDENT, ALUMNI");
        }

        Role role = roleRepository.findByName(requestedRole)
                .orElseThrow(() -> new BusinessRuleException("Role not found: " + requestedRole));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(new HashSet<>(Set.of(role)));
        user.setAccountStatus(
                "ALUMNI".equals(requestedRole) ? AccountStatus.PENDING_VERIFICATION : AccountStatus.ACTIVE);
        user.setEnabled(true);

        User saved = userRepository.save(user);
        log.info("Registered user id={} with role={}", saved.getId(), requestedRole);
        return UserResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        currentUserService.requireOwnerOrAdmin(id, "view this user account");
        User user = findActiveUserOrThrow(id);
        return UserResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllActiveUsers(int page, int size, String sortBy, String sortDir) {
        currentUserService.requireAdmin();
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "id", USER_SORT_FIELDS);
        Page<User> userPage = userRepository.findAllByIsDeletedFalse(pageable);
        if (userPage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        List<Long> userIds = userPage.getContent().stream().map(User::getId).toList();
        Map<Long, User> usersWithRoles = userRepository.findAllWithRolesByIdIn(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        Page<UserResponse> responsePage = userPage
                .map(u -> UserResponse.from(usersWithRoles.getOrDefault(u.getId(), u)));
        return PageResponse.from(responsePage);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        currentUserService.requireOwnerOrAdmin(id, "update this user account");
        User user = findActiveUserOrThrow(id);
        String normalizedEmail = TextUtils.normalizeEmail(request.email());

        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' already exists");
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);

        User updated = userRepository.save(user);
        log.info("Updated user id={}", updated.getId());
        return UserResponse.from(updated);
    }

    @Override
    @Transactional
    public void softDeleteUser(Long id) {
        currentUserService.requireOwnerOrAdmin(id, "delete this user account");
        User user = findActiveUserOrThrow(id);
        user.softDelete();
        userRepository.save(user);
        log.info("Soft-deleted user id={}", id);
    }

    @Override
    @Transactional
    public UserResponse assignRole(Long targetUserId, AssignRoleRequest request) {
        User admin = currentUserService.requireAdmin();
        User targetUser = findActiveUserOrThrow(targetUserId);

        String roleName = request.roleName().trim().toUpperCase();
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new BusinessRuleException("Unknown role: " + roleName));

        targetUser.getRoles().add(role);
        User updated = userRepository.save(targetUser);
        log.info("Admin id={} assigned role={} to user id={}", admin.getId(), roleName, targetUserId);
        return UserResponse.from(updated);
    }

    @Override
    @Transactional
    public AlumniVerificationResponse submitVerification(Long userId, SubmitVerificationRequest request) {
        currentUserService.requireOwnerOrAdmin(userId, "submit verification for this user");
        User user = findActiveUserOrThrow(userId);

        if (!user.hasRole("ALUMNI")) {
            throw new BusinessRuleException("Only users with the ALUMNI role can submit alumni verification");
        }

        if (verificationRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Verification request already exists for user id: " + userId);
        }

        AlumniVerification verification = new AlumniVerification();
        verification.setUser(user);
        verification.setGraduationYear(request.graduationYear());
        verification.setDepartment(request.department().trim());
        verification.setRollNumber(TextUtils.trimToNull(request.rollNumber()));
        verification.setStatus(VerificationStatus.PENDING);

        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        userRepository.save(user);

        AlumniVerification saved = verificationRepository.save(verification);
        log.info("Submitted alumni verification id={} for user id={}", saved.getId(), userId);
        return AlumniVerificationResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AlumniVerificationResponse getVerificationByUserId(Long userId) {
        currentUserService.requireOwnerOrAdmin(userId, "view verification details for this user");
        findActiveUserOrThrow(userId);
        AlumniVerification verification = verificationRepository.findByUserId(userId).orElseThrow(
                () -> new ResourceNotFoundException("Verification record not found for user id: " + userId));
        return AlumniVerificationResponse.from(verification);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlumniVerificationResponse> getPendingVerifications(int page, int size, String sortBy,
            String sortDir) {
        currentUserService.requireAdmin();
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "id", VERIFICATION_SORT_FIELDS);
        Page<AlumniVerificationResponse> results = verificationRepository
                .findAllByStatusAndUserIsDeletedFalse(VerificationStatus.PENDING, pageable)
                .map(AlumniVerificationResponse::from);
        return PageResponse.from(results);
    }

    @Override
    @Transactional
    public AlumniVerificationResponse reviewVerification(Long userId, ReviewVerificationRequest request) {
        User admin = currentUserService.requireAdmin();
        if (request.status() == VerificationStatus.PENDING) {
            throw new BusinessRuleException("Review status must be APPROVED or REJECTED");
        }

        User targetUser = findActiveUserOrThrow(userId);
        AlumniVerification verification = verificationRepository.findByUserId(userId).orElseThrow(
                () -> new ResourceNotFoundException("Verification record not found for user id: " + userId));

        verification.setStatus(request.status());
        verification.setReviewedBy(admin);
        verification.setRemarks(TextUtils.trimToNull(request.remarks()));
        verification.setReviewedAt(Instant.now());

        targetUser.setAccountStatus(
                request.status() == VerificationStatus.APPROVED ? AccountStatus.ACTIVE : AccountStatus.REJECTED);

        userRepository.save(targetUser);
        AlumniVerification saved = verificationRepository.save(verification);
        log.info("Admin id={} reviewed verification for user id={} with status={}", admin.getId(), userId,
                request.status());
        return AlumniVerificationResponse.from(saved);
    }

    private User findActiveUserOrThrow(Long id) {
        return userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
