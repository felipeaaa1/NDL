package com.ndlcommerce.application.dto.user;

import com.ndlcommerce.domain.UserType;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserRecordDTO(
    UUID id, String login, String email, UserType type, LocalDateTime creationTime) {}
