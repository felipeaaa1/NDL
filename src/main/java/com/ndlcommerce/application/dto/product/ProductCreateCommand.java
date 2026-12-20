package com.ndlcommerce.application.dto.product;

import java.util.List;
import java.util.UUID;

public record ProductCreateCommand(
    String name, String description, UUID brand, UUID category, List<ProductSkuCommand> skus) {}
