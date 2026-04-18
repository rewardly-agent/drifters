package com.reward.platform.repository;

import com.reward.platform.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByExternalId(String externalId);
    Optional<AppUser> findByEmail(String email);
}
