package com.ndlcommerce.application.dto.product;

import java.math.BigDecimal;
import java.util.Map;

public record ProductSkuCommand(Map<String, String> attributes, BigDecimal price, Integer stock) {}
