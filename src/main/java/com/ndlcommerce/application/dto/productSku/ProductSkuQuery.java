package com.ndlcommerce.application.dto.productSku;

import java.util.UUID;

public record ProductSkuQuery(String name, String description, UUID brand, UUID category) {}
