package com.alumni.profile.repository;

import com.alumni.profile.entity.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    @Query("SELECT p FROM Profile p JOIN FETCH p.user u WHERE p.id = :id AND p.isDeleted = false AND u.isDeleted = false")
    Optional<Profile> findActiveByIdWithUser(@Param("id") Long id);

    @Query("SELECT p FROM Profile p JOIN FETCH p.user u WHERE u.id = :userId AND p.isDeleted = false AND u.isDeleted = false")
    Optional<Profile> findActiveByUserIdWithUser(@Param("userId") Long userId);

    boolean existsByUserId(Long userId);

    @Query(
            value = """
                    SELECT p FROM Profile p
                    JOIN FETCH p.user u
                    WHERE p.isDeleted = false
                      AND u.isDeleted = false
                      AND (:department IS NULL OR LOWER(p.department) = LOWER(:department))
                      AND (:company IS NULL OR LOWER(p.currentCompany) LIKE LOWER(CONCAT('%', :company, '%')))
                      AND (:graduationYear IS NULL OR p.graduationYear = :graduationYear)
                    """,
            countQuery = """
                    SELECT COUNT(p) FROM Profile p
                    JOIN p.user u
                    WHERE p.isDeleted = false
                      AND u.isDeleted = false
                      AND (:department IS NULL OR LOWER(p.department) = LOWER(:department))
                      AND (:company IS NULL OR LOWER(p.currentCompany) LIKE LOWER(CONCAT('%', :company, '%')))
                      AND (:graduationYear IS NULL OR p.graduationYear = :graduationYear)
                    """
    )
    Page<Profile> searchActiveProfiles(
            @Param("department") String department,
            @Param("company") String company,
            @Param("graduationYear") Integer graduationYear,
            Pageable pageable
    );
}
