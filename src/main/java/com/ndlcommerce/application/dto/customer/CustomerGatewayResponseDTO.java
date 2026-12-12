package com.ndlcommerce.application.dto.customer;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerGatewayResponseDTO(
    UUID id,
    UUID userId,
    String userLogin,
    String name,
    String contact,
    String address,
    boolean active,
    LocalDateTime createdAt) {}
