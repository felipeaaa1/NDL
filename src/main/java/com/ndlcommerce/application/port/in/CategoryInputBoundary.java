package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.category.CategoryRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import java.util.UUID;

public interface CategoryInputBoundary {
  CategoryResponseDTO create(CategoryRequestDTO requestDTO);

  PaginatedResult<?> list(CategoryRequestDTO filter, int page, int size);

  CategoryResponseDTO getById(UUID uuid);

  CategoryResponseDTO updateCategory(UUID uuid, CategoryRequestDTO requestModel);

  Object deleteCategory(UUID categoryId);
}
