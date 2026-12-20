package com.ndlcommerce.application.dto.productSku;

import com.ndlcommerce.application.model.OrderCursor;
import java.util.List;

public record ProductSkuListView(List<ProductSkuResponseDTO> items, OrderCursor nextCursor) {}
