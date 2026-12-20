package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.dto.productSku.ProductSkuQuery;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.in.ProductSkuInputBoundary;
import com.ndlcommerce.application.port.out.ProductSkuPresenter;
import com.ndlcommerce.application.port.out.ProductSkuRegisterDsGateway;

public class ProductSkuInteractor implements ProductSkuInputBoundary {

  private final ProductSkuRegisterDsGateway productSkuGateway;
  private final ProductSkuPresenter productSkuPresenter;

  public ProductSkuInteractor(
      ProductSkuRegisterDsGateway productSkuGateway, ProductSkuPresenter productSkuPresenter) {
    this.productSkuGateway = productSkuGateway;
    this.productSkuPresenter = productSkuPresenter;
  }

  @Override
  public ProductSkuListView list(ProductFilterDTO filter, OrderCursor cursor, int size) {
    ProductSkuQuery query =
        new ProductSkuQuery(
            filter != null ? filter.getName() : null,
            filter != null ? filter.getDescription() : null,
            filter != null ? filter.getBrand() : null,
            filter != null ? filter.getCategory() : null);

    SliceResult<ProductSkuResponseDTO> result = productSkuGateway.list(query, cursor, size);

    return productSkuPresenter.prepareListSuccessView(result);
  }
}
