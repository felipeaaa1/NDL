package com.ndlcommerce.application.dto.user;

import java.util.UUID;

public record EmailValidationRecordDTO(UUID id, UUID userId, boolean expired, boolean used) {}
