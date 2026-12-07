package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.brand.BrandDbRequestDTO;
import com.ndlcommerce.application.dto.brand.BrandGatewayResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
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
