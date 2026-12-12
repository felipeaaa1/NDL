package com.ndlcommerce.application.dto.category;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryGatewayResponseDTO(
    UUID id, String name, UUID parentId, LocalDateTime createdAt) {}
