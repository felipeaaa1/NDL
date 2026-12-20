package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.model.OrderCursor;

public interface ProductSkuInputBoundary {

  ProductSkuListView list(ProductFilterDTO filter, OrderCursor cursor, int size);
}
