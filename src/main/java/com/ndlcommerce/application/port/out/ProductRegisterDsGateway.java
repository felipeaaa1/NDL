package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.product.ProductDbRequestDTO;
import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.dto.product.ProductUpdateCommand;
import com.ndlcommerce.application.model.SliceResult;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProductRegisterDsGateway {

  boolean existsByName(String name);

  SliceResult<ProductResponseDTO> list(ProductDbRequestDTO requestDTO, Integer page, Integer size);

  ProductResponseDTO save(ProductDbRequestDTO requestDTO);

  Optional<ProductResponseDTO> findById(UUID uuid);

  boolean existsByNameAndIdNot(String name, UUID uuid);

  ProductResponseDTO update(UUID productId, ProductUpdateCommand requestDTO);

  void delete(UUID productId);

  boolean skuCodesExist(Set<String> uniqueSkuCodes);
}
