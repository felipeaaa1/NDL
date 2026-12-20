package com.ndlcommerce.adapters.out.persistence.jpa.user;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

  UserJpaEntity findByLoginAndEnabledIsTrue(String name);

  Boolean existsByLogin(String name);

  Boolean existsByEmail(String name);

  boolean existsByLoginAndIdNot(String name, UUID id);

  boolean existsByEmailAndIdNot(String email, UUID userId);
}
