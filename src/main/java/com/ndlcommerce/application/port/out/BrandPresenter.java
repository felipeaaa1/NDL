package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.brand.BrandResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;

public interface BrandPresenter {

  BrandResponseDTO prepareFailView(String error);

  BrandResponseDTO prepareSuccessView(BrandResponseDTO response);

  PaginatedResult<BrandResponseDTO> prepareListSuccessView(PaginatedResult<BrandResponseDTO> list);
}
