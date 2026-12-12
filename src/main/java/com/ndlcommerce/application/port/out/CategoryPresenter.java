package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.category.CategoryResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;

public interface CategoryPresenter {
  public CategoryResponseDTO prepareFailView(String nameNotValid);

  public CategoryResponseDTO prepareSuccessView(CategoryResponseDTO response);

  PaginatedResult<CategoryResponseDTO> prepareListSuccessView(
      PaginatedResult<CategoryResponseDTO> list);
}
