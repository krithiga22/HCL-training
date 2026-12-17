package com.alumni.mentorship.repository;

import com.alumni.mentorship.entity.Mentor;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MentorRepository extends JpaRepository<Mentor, Long> {

    boolean existsByUserId(Long userId);

    @Query("SELECT m FROM Mentor m JOIN FETCH m.user u WHERE m.id = :id AND m.isDeleted = false AND u.isDeleted = false")
    Optional<Mentor> findActiveByIdWithUser(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Mentor m JOIN FETCH m.user u WHERE m.id = :id AND m.isDeleted = false AND u.isDeleted = false")
    Optional<Mentor> findActiveByIdForUpdate(@Param("id") Long id);

    @Query("SELECT m FROM Mentor m JOIN FETCH m.user u WHERE u.id = :userId AND m.isDeleted = false AND u.isDeleted = false")
    Optional<Mentor> findActiveByUserIdWithUser(@Param("userId") Long userId);

    @Query(
            value = """
                    SELECT m FROM Mentor m
                    JOIN FETCH m.user u
                    WHERE m.isDeleted = false
                      AND u.isDeleted = false
                      AND (:available IS NULL OR m.available = :available)
                      AND (:expertise IS NULL OR LOWER(m.expertiseArea) LIKE LOWER(CONCAT('%', :expertise, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(m) FROM Mentor m
                    JOIN m.user u
                    WHERE m.isDeleted = false
                      AND u.isDeleted = false
                      AND (:available IS NULL OR m.available = :available)
                      AND (:expertise IS NULL OR LOWER(m.expertiseArea) LIKE LOWER(CONCAT('%', :expertise, '%')))
                    """
    )
    Page<Mentor> searchActiveMentors(
            @Param("expertise") String expertise,
            @Param("available") Boolean available,
            Pageable pageable
    );
}
