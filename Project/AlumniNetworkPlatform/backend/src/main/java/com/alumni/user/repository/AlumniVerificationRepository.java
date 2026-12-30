package com.alumni.user.repository;

import com.alumni.user.entity.AlumniVerification;
import com.alumni.user.entity.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlumniVerificationRepository extends JpaRepository<AlumniVerification, Long> {

    @EntityGraph(attributePaths = { "user", "reviewedBy" })
    Optional<AlumniVerification> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    @EntityGraph(attributePaths = { "user", "reviewedBy" })
    Page<AlumniVerification> findAllByStatusAndUserIsDeletedFalse(VerificationStatus status, Pageable pageable);
}
