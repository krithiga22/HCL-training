package com.alumni.profile.repository;

import com.alumni.profile.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {

    List<Education> findAllByProfileIdOrderByStartYearDesc(Long profileId);

    Optional<Education> findByIdAndProfileId(Long id, Long profileId);
}
