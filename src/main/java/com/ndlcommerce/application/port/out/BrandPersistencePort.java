package com.ndlcommerce.application.port.out;

import com.ndlcommerce.useCase.model.PaginatedResult;
import com.ndlcommerce.application.DTO.brand.BrandDbRequestDTO;
import com.ndlcommerce.application.DTO.brand.BrandGatewayResponseDTO;
import java.util.Optional;
import java.util.UUID;

public interface BrandPersistencePort {

  boolean existsByName(String name);

  BrandGatewayResponseDTO save(BrandDbRequestDTO dbRequest);

  PaginatedResult<BrandGatewayResponseDTO> list(BrandDbRequestDTO filter, int page, int size);

  Optional<BrandGatewayResponseDTO> getById(UUID uuid);

  boolean existsByNameAndNotId(String name, UUID uuid);

  BrandGatewayResponseDTO update(UUID uuid, BrandDbRequestDTO dbRequestDTO);

  void delete(UUID uuid);
}
