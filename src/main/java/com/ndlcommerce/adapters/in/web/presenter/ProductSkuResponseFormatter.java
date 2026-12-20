package com.ndlcommerce.adapters.in.web.presenter;

import com.ndlcommerce.adapters.in.web.cursor.CursorUtil;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.ProductSkuPresenter;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ProductSkuResponseFormatter implements ProductSkuPresenter {

  @Override
  public ProductSkuListView prepareListSuccessView(
      SliceResult<ProductSkuResponseDTO> listProductSkuResponseDTO) {

    OrderCursor nextCursor =
        listProductSkuResponseDTO.hasNext()
            ? new OrderCursor(
                listProductSkuResponseDTO.items().getLast().createdAt(),
                listProductSkuResponseDTO.items().getLast().skuId())
            : null;

    return new ProductSkuListView(listProductSkuResponseDTO.items(), nextCursor);
  }

  public Map<String, Object> formatHttpResponse(ProductSkuListView listProductSkuResponse) {
    String nextCursor =
        listProductSkuResponse.nextCursor() == null
            ? null
            : CursorUtil.encode(listProductSkuResponse.nextCursor());

    Map<String, Object> objectMapWithCursor = new HashMap<>();
    objectMapWithCursor.put("data", listProductSkuResponse.items());
    objectMapWithCursor.put("nextCursor", nextCursor);
    return objectMapWithCursor;
  }
}
