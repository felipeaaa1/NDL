package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.productSku.ProductSkuQuery;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.model.SliceResult;

public interface ProductSkuRegisterDsGateway {

  SliceResult<ProductSkuResponseDTO> list(ProductSkuQuery query, OrderCursor cursor, int size);
}
