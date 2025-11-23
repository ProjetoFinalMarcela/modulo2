package com.projectfinal.identity.infrastructure.repository;

import com.projectfinal.identity.infrastructure.persistence.UserAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepositoryJpa extends JpaRepository<UserAccountEntity, Long> {

    Optional<UserAccountEntity> findByUsername(String username);
}
