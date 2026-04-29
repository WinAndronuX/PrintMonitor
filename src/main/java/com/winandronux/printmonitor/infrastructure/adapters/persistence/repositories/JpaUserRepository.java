package com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories;

import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByUsername(String username);
}
