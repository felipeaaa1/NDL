package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.user.EmailValidationRecordDTO;
import java.util.Optional;
import java.util.UUID;

public interface EmailValidationDsGateway {
  UUID createValidationToken(UUID userId);

  Optional<EmailValidationRecordDTO> getById(UUID uuid);

  void markUsedToken(UUID tokenId);

  void markUsedPreviousTokens(UUID userId);
}
