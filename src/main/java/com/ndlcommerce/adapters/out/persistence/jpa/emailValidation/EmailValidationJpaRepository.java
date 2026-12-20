package com.ndlcommerce.adapters.out.persistence.jpa.emailValidation;

import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailValidationJpaRepository
    extends JpaRepository<EmailValidationJpaEntity, UUID> {
  List<EmailValidationJpaEntity> findByUserAndUsedAtIsNull(UserJpaEntity user);
}
