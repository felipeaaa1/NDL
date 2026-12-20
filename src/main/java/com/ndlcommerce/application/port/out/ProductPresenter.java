package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.model.SliceResult;

public interface ProductPresenter {

  ProductResponseDTO prepareSuccessView(ProductResponseDTO product);

  ProductResponseDTO prepareFailView(String error);

  SliceResult<ProductResponseDTO> prepareListSuccessView(SliceResult<ProductResponseDTO> list);
}
