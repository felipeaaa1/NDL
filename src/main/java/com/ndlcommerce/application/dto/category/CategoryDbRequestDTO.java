package com.ndlcommerce.application.dto.category;

import java.util.UUID;
import lombok.Getter;

public record CategoryDbRequestDTO(@Getter String name, @Getter UUID parentId) {}
