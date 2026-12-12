package com.ndlcommerce.application.dto.user;

import com.ndlcommerce.domain.UserType;
import java.util.UUID;

public record UserGatewayResponseDTO(
    UUID id, String login, UserType type, String email, boolean enabled) {}
