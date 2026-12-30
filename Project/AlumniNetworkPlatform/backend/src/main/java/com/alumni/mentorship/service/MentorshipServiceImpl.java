package com.alumni.mentorship.service;

import com.alumni.common.exception.BusinessRuleException;
import com.alumni.common.exception.DuplicateResourceException;
import com.alumni.common.exception.ForbiddenOperationException;
import com.alumni.common.exception.ResourceNotFoundException;
import com.alumni.common.response.PageResponse;
import com.alumni.common.util.PaginationUtils;
import com.alumni.common.util.TextUtils;
import com.alumni.mentorship.dto.CreateMentorRequest;
import com.alumni.mentorship.dto.CreateMentorshipRequest;
import com.alumni.mentorship.dto.MentorResponse;
import com.alumni.mentorship.dto.MentorshipRequestResponse;
import com.alumni.mentorship.dto.UpdateMentorRequest;
import com.alumni.mentorship.dto.UpdateMentorshipStatusRequest;
import com.alumni.mentorship.entity.Mentor;
import com.alumni.mentorship.entity.MentorshipRequest;
import com.alumni.mentorship.entity.MentorshipStatus;
import com.alumni.mentorship.repository.MentorRepository;
import com.alumni.mentorship.repository.MentorshipRequestRepository;
import com.alumni.security.CurrentUserService;
import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.User;
import com.alumni.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MentorshipServiceImpl implements MentorshipService {

    private static final Logger log = LoggerFactory.getLogger(MentorshipServiceImpl.class);
    private static final Set<String> MENTOR_SORT_FIELDS = Set.of("id", "yearsOfExperience", "maxMentees", "available",
            "createdAt");
    private static final Set<String> REQUEST_SORT_FIELDS = Set.of("id", "createdAt", "status");

    private final MentorRepository mentorRepository;
    private final MentorshipRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public MentorshipServiceImpl(MentorRepository mentorRepository, MentorshipRequestRepository requestRepository,
            UserRepository userRepository, CurrentUserService currentUserService) {
        this.mentorRepository = mentorRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public MentorResponse registerMentor(CreateMentorRequest request) {
        currentUserService.requireOwnerOrAdmin(request.userId(), "register a mentor profile for another user");
        User user = requireActiveAccountUser(request.userId());
        if (!user.hasRole("ALUMNI") && !user.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("Only verified ALUMNI or ADMIN users can register as mentors");
        }
        if (mentorRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException("Mentor profile already exists for user id: " + user.getId());
        }

        Mentor mentor = new Mentor();
        mentor.setUser(user);
        mentor.setExpertiseArea(request.expertiseArea().trim());
        mentor.setYearsOfExperience(request.yearsOfExperience());
        mentor.setMaxMentees(request.maxMentees());
        mentor.setAvailable(request.available());
        mentor.setBio(TextUtils.trimToNull(request.bio()));

        Mentor saved = mentorRepository.save(mentor);
        log.info("Registered mentor id={} for userId={}", saved.getId(), user.getId());
        return MentorResponse.from(saved, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public MentorResponse getMentorById(Long mentorId) {
        Mentor mentor = requireActiveMentor(mentorId);
        long activeMentees = requestRepository.countByMentorIdAndStatus(mentor.getId(), MentorshipStatus.ACCEPTED);
        return MentorResponse.from(mentor, activeMentees);
    }

    @Override
    @Transactional(readOnly = true)
    public MentorResponse getMentorByUserId(Long userId) {
        requireActiveUser(userId);
        Mentor mentor = mentorRepository.findActiveByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active mentor not found for user id: " + userId));
        long activeMentees = requestRepository.countByMentorIdAndStatus(mentor.getId(), MentorshipStatus.ACCEPTED);
        return MentorResponse.from(mentor, activeMentees);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MentorResponse> getActiveMentors(String expertise, Boolean available, int page, int size,
            String sortBy, String sortDir) {
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, "id", MENTOR_SORT_FIELDS);
        Page<Mentor> mentorPage = mentorRepository.searchActiveMentors(TextUtils.trimToNull(expertise), available,
                pageable);
        if (mentorPage.isEmpty()) {
            return PageResponse.from(Page.empty(pageable));
        }

        List<Long> mentorIds = mentorPage.getContent().stream().map(Mentor::getId).toList();
        Map<Long, Long> activeMenteeCounts = PaginationUtils
                .toCountMap(requestRepository.countGroupedByMentorIdsAndStatus(mentorIds, MentorshipStatus.ACCEPTED));

        Page<MentorResponse> pageData = mentorPage
                .map(mentor -> MentorResponse.from(mentor, activeMenteeCounts.getOrDefault(mentor.getId(), 0L)));
        return PageResponse.from(pageData);
    }

    @Override
    @Transactional
    public MentorResponse updateMentor(Long mentorId, UpdateMentorRequest request) {
        Mentor mentor = requireActiveMentor(mentorId);
        currentUserService.requireOwnerOrAdmin(mentor.getUser().getId(), "update this mentor profile");
        long activeMentees = requestRepository.countByMentorIdAndStatus(mentor.getId(), MentorshipStatus.ACCEPTED);
        if (request.maxMentees() < activeMentees) {
            throw new BusinessRuleException(
                    "Maximum mentees cannot be less than current accepted mentees (" + activeMentees + ")");
        }

        mentor.setExpertiseArea(request.expertiseArea().trim());
        mentor.setYearsOfExperience(request.yearsOfExperience());
        mentor.setMaxMentees(request.maxMentees());
        mentor.setAvailable(request.available());
        mentor.setBio(TextUtils.trimToNull(request.bio()));

        Mentor updated = mentorRepository.save(mentor);
        log.info("Updated mentor id={}", updated.getId());
        return MentorResponse.from(updated, activeMentees);
    }

    @Override
    @Transactional
    public void softDeleteMentor(Long mentorId) {
        Mentor mentor = requireActiveMentor(mentorId);
        currentUserService.requireOwnerOrAdmin(mentor.getUser().getId(), "delete this mentor profile");
        mentor.softDelete();
        mentorRepository.save(mentor);
        log.info("Soft-deleted mentor id={}", mentorId);
    }

    @Override
    @Transactional
    public MentorshipRequestResponse submitRequest(CreateMentorshipRequest request) {
        currentUserService.requireOwnerOrAdmin(request.studentId(), "submit a mentorship request for another student");
        Mentor mentor = mentorRepository.findActiveByIdForUpdate(request.mentorId()).orElseThrow(
                () -> new ResourceNotFoundException("Active mentor not found with id: " + request.mentorId()));
        User student = requireActiveAccountUser(request.studentId());

        if (!mentor.isAvailable()) {
            throw new BusinessRuleException("Mentor is currently marked unavailable for new requests");
        }
        if (mentor.getUser().getId().equals(student.getId())) {
            throw new BusinessRuleException("Users cannot send a mentorship request to themselves");
        }
        boolean activeRequestExists = requestRepository.existsByMentorIdAndStudentIdAndStatusIn(mentor.getId(),
                student.getId(), List.of(MentorshipStatus.PENDING, MentorshipStatus.ACCEPTED));
        if (activeRequestExists) {
            throw new DuplicateResourceException("An active mentorship request or relationship already exists");
        }

        long activeMentees = requestRepository.countByMentorIdAndStatus(mentor.getId(), MentorshipStatus.ACCEPTED);
        if (activeMentees >= mentor.getMaxMentees()) {
            throw new BusinessRuleException(
                    "Mentor has reached maximum mentee capacity (" + mentor.getMaxMentees() + ")");
        }

        MentorshipRequest entity = new MentorshipRequest();
        entity.setMentor(mentor);
        entity.setStudent(student);
        entity.setTopic(request.topic().trim());
        entity.setMessage(TextUtils.trimToNull(request.message()));
        entity.setStatus(MentorshipStatus.PENDING);

        MentorshipRequest saved = requestRepository.save(entity);
        log.info("Submitted mentorship request id={} from studentId={} to mentorId={}", saved.getId(), student.getId(),
                mentor.getId());
        return MentorshipRequestResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MentorshipRequestResponse getRequestById(Long requestId) {
        MentorshipRequest request = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Mentorship request not found with id: " + requestId));
        User current = currentUserService.requireCurrentUser();
        boolean isMentorOwner = request.getMentor().getUser().getId().equals(current.getId());
        boolean isStudentOwner = request.getStudent().getId().equals(current.getId());
        if (!isMentorOwner && !isStudentOwner && !current.hasRole("ADMIN")) {
            throw new ForbiddenOperationException("You do not have permission to view this mentorship request");
        }
        return MentorshipRequestResponse.from(request);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MentorshipRequestResponse> getRequestsForMentor(Long mentorId, MentorshipStatus status,
            int page, int size, String sortBy, String sortDir) {
        Mentor mentor = requireActiveMentor(mentorId);
        currentUserService.requireOwnerOrAdmin(mentor.getUser().getId(), "view another mentor's requests");
        Pageable pageable = PaginationUtils.buildDescDefaultPageable(page, size, sortBy, sortDir, "createdAt",
                REQUEST_SORT_FIELDS);
        return PageResponse.from(requestRepository.findPageByMentorIdAndStatusWithDetails(mentorId, status, pageable)
                .map(MentorshipRequestResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MentorshipRequestResponse> getRequestsForStudent(Long studentId, MentorshipStatus status,
            int page, int size, String sortBy, String sortDir) {
        currentUserService.requireOwnerOrAdmin(studentId, "view another student's mentorship requests");
        requireActiveUser(studentId);
        Pageable pageable = PaginationUtils.buildDescDefaultPageable(page, size, sortBy, sortDir, "createdAt",
                REQUEST_SORT_FIELDS);
        return PageResponse.from(requestRepository.findPageByStudentIdAndStatusWithDetails(studentId, status, pageable)
                .map(MentorshipRequestResponse::from));
    }

    @Override
    @Transactional
    public MentorshipRequestResponse updateRequestStatus(Long requestId, UpdateMentorshipStatusRequest req) {
        MentorshipRequest entity = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Mentorship request not found with id: " + requestId));

        User actor = currentUserService.requireActiveAccountUser();
        boolean isAdmin = actor.hasRole("ADMIN");
        boolean isMentorOwner = entity.getMentor().getUser().getId().equals(actor.getId());
        boolean isStudentOwner = entity.getStudent().getId().equals(actor.getId());

        switch (req.status()) {
            case ACCEPTED -> {
                if (!isMentorOwner && !isAdmin) {
                    throw new ForbiddenOperationException("Only the mentor or an ADMIN can accept requests");
                }
                if (entity.getStatus() != MentorshipStatus.PENDING) {
                    throw new BusinessRuleException("Only PENDING requests can be accepted");
                }
                Mentor lockedMentor = mentorRepository.findActiveByIdForUpdate(entity.getMentor().getId())
                        .orElseThrow(() -> new BusinessRuleException("Mentor is inactive or unavailable"));
                if (!lockedMentor.isAvailable()) {
                    throw new BusinessRuleException("Mentor is inactive or unavailable");
                }
                long activeMentees = requestRepository.countByMentorIdAndStatus(lockedMentor.getId(),
                        MentorshipStatus.ACCEPTED);
                if (activeMentees >= lockedMentor.getMaxMentees()) {
                    throw new BusinessRuleException("Mentor has reached maximum mentee capacity");
                }
            }
            case REJECTED -> {
                if (!isMentorOwner && !isAdmin) {
                    throw new ForbiddenOperationException("Only the mentor or an ADMIN can reject requests");
                }
                if (entity.getStatus() != MentorshipStatus.PENDING) {
                    throw new BusinessRuleException("Only PENDING requests can be rejected");
                }
            }
            case COMPLETED -> {
                if (!isMentorOwner && !isAdmin) {
                    throw new ForbiddenOperationException("Only the mentor or an ADMIN can complete a mentorship");
                }
                if (entity.getStatus() != MentorshipStatus.ACCEPTED) {
                    throw new BusinessRuleException("Only ACCEPTED mentorships can be marked COMPLETED");
                }
            }
            case CANCELLED -> {
                if (!isStudentOwner && !isAdmin) {
                    throw new ForbiddenOperationException("Only the requesting student or an ADMIN can cancel");
                }
                if (entity.getStatus() != MentorshipStatus.PENDING && entity.getStatus() != MentorshipStatus.ACCEPTED) {
                    throw new BusinessRuleException("Only PENDING or ACCEPTED mentorships can be cancelled");
                }
            }
            case PENDING -> throw new BusinessRuleException("Cannot transition mentorship status back to PENDING");
        }

        entity.setStatus(req.status());
        MentorshipRequest saved = requestRepository.save(entity);
        log.info("Updated mentorship request id={} status to {} by actorId={}", requestId, req.status(), actor.getId());
        return MentorshipRequestResponse.from(saved);
    }

    private Mentor requireActiveMentor(Long mentorId) {
        return mentorRepository.findActiveByIdWithUser(mentorId)
                .orElseThrow(() -> new ResourceNotFoundException("Active mentor not found with id: " + mentorId));
    }

    private User requireActiveUser(Long userId) {
        return userRepository.findByIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
    }

    private User requireActiveAccountUser(Long userId) {
        User user = requireActiveUser(userId);
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("User account must be ACTIVE for mentorship operations; current status is "
                    + user.getAccountStatus());
        }
        return user;
    }
}
