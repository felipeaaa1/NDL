package com.ndlcommerce.application.port.out;

import com.ndlcommerce.useCase.model.PaginatedResult;
import com.ndlcommerce.application.DTO.brand.BrandResponseDTO;

public interface BrandPresenter {

  BrandResponseDTO prepareFailView(String error);

  BrandResponseDTO prepareSuccessView(BrandResponseDTO response);

  PaginatedResult<BrandResponseDTO> prepareListSuccessView(PaginatedResult<BrandResponseDTO> list);
}
