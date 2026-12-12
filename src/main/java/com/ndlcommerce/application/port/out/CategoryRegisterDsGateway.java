package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRegisterDsGateway {
  boolean existsByName(String name);

  CategoryGatewayResponseDTO save(CategoryDbRequestDTO dbRequest);

  boolean existsById(UUID parentId);

  PaginatedResult<CategoryGatewayResponseDTO> list(
      CategoryDbRequestDTO request, int page, int size);

  Optional<CategoryGatewayResponseDTO> getById(UUID uuid);

  boolean existsByNameAndNotId(String name, UUID uuid);

  CategoryGatewayResponseDTO update(UUID categoryUUID, CategoryDbRequestDTO categoryDbRequestDTO);

  void delete(UUID categoryId);
}
