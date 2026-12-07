package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.brand.BrandFilterDTO;
import com.ndlcommerce.application.dto.brand.BrandRequestDTO;
import com.ndlcommerce.application.dto.brand.BrandResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import java.util.UUID;

public interface BrandUseCase {
  BrandResponseDTO create(BrandRequestDTO requestDTO);

  PaginatedResult<BrandResponseDTO> list(BrandFilterDTO filter, int page, int size);

  BrandResponseDTO getById(UUID uuid);

  BrandResponseDTO updateBrand(UUID uuid, BrandRequestDTO requestDTO);

  BrandResponseDTO deleteBrand(UUID brandId);
}
