package com.ndlcommerce.application.port.in;

import com.ndlcommerce.useCase.model.PaginatedResult;
import com.ndlcommerce.application.DTO.brand.BrandFilterDTO;
import com.ndlcommerce.application.DTO.brand.BrandRequestDTO;
import com.ndlcommerce.application.DTO.brand.BrandResponseDTO;
import java.util.UUID;

public interface BrandUseCase {
  BrandResponseDTO create(BrandRequestDTO requestDTO);

  PaginatedResult<BrandResponseDTO> list(BrandFilterDTO filter, int page, int size);

  BrandResponseDTO getById(UUID uuid);

  BrandResponseDTO updateBrand(UUID uuid, BrandRequestDTO requestDTO);

  BrandResponseDTO deleteBrand(UUID brandId);
}
