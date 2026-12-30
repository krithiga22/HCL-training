package com.alumni;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.profile.dto.CreateProfileRequest;
import com.alumni.profile.dto.ProfileResponse;
import com.alumni.profile.repository.PrivacySettingRepository;
import com.alumni.profile.repository.ProfileRepository;
import com.alumni.profile.service.ProfileService;
import com.alumni.user.dto.RegisterUserRequest;
import com.alumni.user.dto.ReviewVerificationRequest;
import com.alumni.user.dto.SubmitVerificationRequest;
import com.alumni.user.dto.UserResponse;
import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.User;
import com.alumni.user.entity.VerificationStatus;
import com.alumni.user.repository.AlumniVerificationRepository;
import com.alumni.user.repository.RoleRepository;
import com.alumni.user.repository.UserRepository;
import com.alumni.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TransactionBehaviorIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AlumniVerificationRepository verificationRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PrivacySettingRepository privacySettingRepository;

    @Test
    void transactionalServiceCommitsMultiTableWritesAndRollsBackOnFailure() {
        UserResponse alumni = null;
        ProfileResponse profile = null;
        User savedAdmin = null;
        try {
            // 1. Register an alumni user -> auto-committed at @Transactional service boundary
            alumni = userService.registerUser(
                    new RegisterUserRequest("Tx Alumni", "tx.alumni@alumni.edu", "Password@123", "ALUMNI"));

            // Authenticate as the alumni user for self-service verification and profile creation
            authenticate("tx.alumni@alumni.edu", "ROLE_ALUMNI");

            // 2. Submit verification updates users.account_status and creates alumni_verifications together
            userService.submitVerification(alumni.id(), new SubmitVerificationRequest(2021, "IT", "TX2021-01"));
            assertTrue(verificationRepository.existsByUserId(alumni.id()));

            // 3. Create profile commits both profiles and default privacy_settings atomically
            profile = profileService.createProfile(new CreateProfileRequest(alumni.id(), "Engineer", "Bio", "IT", 2021,
                    "HCLTech", "SDE", "Chennai", "+91-9000000000", null, null));
            assertTrue(profileRepository.findById(profile.id()).isPresent());
            assertTrue(privacySettingRepository.findByProfileId(profile.id()).isPresent());

            // 4. Create an admin and verify invalid review throws BusinessRuleException and leaves status unchanged
            User admin = new User();
            admin.setFullName("Tx Admin");
            admin.setEmail("tx.admin@alumni.edu");
            admin.setPasswordHash("hashed-password-placeholder");
            admin.setAccountStatus(AccountStatus.ACTIVE);
            admin.setRoles(new HashSet<>(Set.of(roleRepository.findByName("ADMIN").orElseThrow())));
            savedAdmin = userRepository.save(admin);

            authenticate("tx.admin@alumni.edu", "ROLE_ADMIN");

            Long alumniId = alumni.id();
            assertThrows(BusinessRuleException.class, () -> userService.reviewVerification(alumniId,
                    new ReviewVerificationRequest(VerificationStatus.PENDING, "Invalid")));

            User unchangedAlumni = userRepository.findById(alumni.id()).orElseThrow();
            assertEquals(AccountStatus.PENDING_VERIFICATION, unchangedAlumni.getAccountStatus());
        } finally {
            SecurityContextHolder.clearContext();
            // Cleanup records committed during non-@Transactional integration test
            if (profile != null) {
                privacySettingRepository.findByProfileId(profile.id()).ifPresent(privacySettingRepository::delete);
                profileRepository.deleteById(profile.id());
            }
            if (alumni != null) {
                verificationRepository.findByUserId(alumni.id()).ifPresent(verificationRepository::delete);
                userRepository.deleteById(alumni.id());
            }
            if (savedAdmin != null) {
                userRepository.deleteById(savedAdmin.getId());
            }
        }
    }

    private void authenticate(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
