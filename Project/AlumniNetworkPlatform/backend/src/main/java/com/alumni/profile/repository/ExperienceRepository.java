package com.alumni.profile.repository;

import com.alumni.profile.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findAllByProfileIdOrderByStartDateDesc(Long profileId);

    Optional<Experience> findByIdAndProfileId(Long id, Long profileId);
}
