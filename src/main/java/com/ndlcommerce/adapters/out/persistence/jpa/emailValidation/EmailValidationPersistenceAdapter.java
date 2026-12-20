package com.ndlcommerce.adapters.out.persistence.jpa.emailValidation;

import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.user.UserJpaRepository;
import com.ndlcommerce.application.dto.user.EmailValidationRecordDTO;
import com.ndlcommerce.application.port.out.EmailValidationDsGateway;
import java.time.Duration;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class EmailValidationPersistenceAdapter implements EmailValidationDsGateway {
  private final EmailValidationJpaRepository jpaEmailRepository;
  private final UserJpaRepository userRepository;

  public EmailValidationPersistenceAdapter(
      EmailValidationJpaRepository jpaEmailRepository, UserJpaRepository userRepository) {
    this.jpaEmailRepository = jpaEmailRepository;
    this.userRepository = userRepository;
  }

  @Override
  public UUID createValidationToken(UUID userId) {
    UserJpaEntity user = findUser(userId);
    Instant expiresAt = Instant.now().plus(Duration.ofHours(24));

    return jpaEmailRepository.save(new EmailValidationJpaEntity(user, expiresAt)).getId();
  }

  @Override
  public Optional<EmailValidationRecordDTO> getById(UUID uuid) {
    return jpaEmailRepository
        .findById(uuid)
        .map(
            entity ->
                new EmailValidationRecordDTO(
                    entity.getId(), entity.getUser().getId(), entity.isExpired(), entity.isUsed()));
  }

  @Override
  public void markUsedToken(UUID tokenId) {
    jpaEmailRepository
        .findById(tokenId)
        .ifPresent(
            entity -> {
              entity.setUsedAt(Instant.now());
              jpaEmailRepository.save(entity);
            });
  }

  @Override
  public void markUsedPreviousTokens(UUID userId) {
    for (EmailValidationJpaEntity validation :
        jpaEmailRepository.findByUserAndUsedAtIsNull(findUser(userId))) {
      validation.setUsedAt(Instant.now());
      jpaEmailRepository.save(validation);
    }
  }

  private UserJpaEntity findUser(UUID userId) {
    return userRepository.findById(userId).orElseThrow(NoSuchElementException::new);
  }
}
