package com.alumni.profile.repository;

import com.alumni.profile.entity.PrivacySetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PrivacySettingRepository extends JpaRepository<PrivacySetting, Long> {

    Optional<PrivacySetting> findByProfileId(Long profileId);

    List<PrivacySetting> findAllByProfileIdIn(Collection<Long> profileIds);
}
