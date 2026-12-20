package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.product.ProductCreateCommand;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.dto.product.ProductUpdateCommand;
import com.ndlcommerce.application.model.SliceResult;
import java.util.UUID;

public interface ProductInputBoundary {

  ProductResponseDTO create(ProductCreateCommand requestDTO);

  SliceResult<ProductResponseDTO> list(ProductFilterDTO filter, int page, int size);

  ProductResponseDTO getById(UUID productId);

  ProductResponseDTO updateProduct(UUID productId, ProductUpdateCommand requestDTO);

  ProductResponseDTO deleteProduct(UUID productId);
}
