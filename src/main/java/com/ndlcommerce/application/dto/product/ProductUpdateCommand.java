package com.ndlcommerce.application.dto.product;

import java.util.UUID;

public record ProductUpdateCommand(String name, String description, UUID brand, UUID category) {}
