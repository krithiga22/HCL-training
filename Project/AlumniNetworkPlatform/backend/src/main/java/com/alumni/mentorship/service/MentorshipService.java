package com.alumni.mentorship.service;

import com.alumni.common.response.PageResponse;
import com.alumni.mentorship.dto.CreateMentorRequest;
import com.alumni.mentorship.dto.CreateMentorshipRequest;
import com.alumni.mentorship.dto.MentorResponse;
import com.alumni.mentorship.dto.MentorshipRequestResponse;
import com.alumni.mentorship.dto.UpdateMentorRequest;
import com.alumni.mentorship.dto.UpdateMentorshipStatusRequest;
import com.alumni.mentorship.entity.MentorshipStatus;

public interface MentorshipService {

    MentorResponse registerMentor(CreateMentorRequest request);

    MentorResponse getMentorById(Long mentorId);

    MentorResponse getMentorByUserId(Long userId);

    PageResponse<MentorResponse> getActiveMentors(
            String expertise,
            Boolean available,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    MentorResponse updateMentor(Long mentorId, UpdateMentorRequest request);

    void softDeleteMentor(Long mentorId);

    MentorshipRequestResponse submitRequest(CreateMentorshipRequest request);

    MentorshipRequestResponse getRequestById(Long requestId);

    PageResponse<MentorshipRequestResponse> getRequestsForMentor(
            Long mentorId,
            MentorshipStatus status,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PageResponse<MentorshipRequestResponse> getRequestsForStudent(
            Long studentId,
            MentorshipStatus status,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    MentorshipRequestResponse updateRequestStatus(Long requestId, UpdateMentorshipStatusRequest request);
}
