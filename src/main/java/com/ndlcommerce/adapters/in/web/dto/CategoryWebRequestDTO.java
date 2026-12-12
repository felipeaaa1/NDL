package com.ndlcommerce.adapters.in.web.dto;

import java.util.UUID;

public record CategoryWebRequestDTO(String name, UUID parentId) {}
