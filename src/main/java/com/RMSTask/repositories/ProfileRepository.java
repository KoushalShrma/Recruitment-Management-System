package com.RMSTask.repositories;

import com.RMSTask.models.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByApplicant_UserId(Long userId);
}
