package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.SliceResult;

public interface ProductSkuPresenter {

  ProductSkuListView prepareListSuccessView(SliceResult<ProductSkuResponseDTO> result);
}
