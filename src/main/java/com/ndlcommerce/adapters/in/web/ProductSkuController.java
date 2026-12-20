package com.ndlcommerce.adapters.in.web;

import com.ndlcommerce.adapters.in.web.cursor.CursorUtil;
import com.ndlcommerce.adapters.in.web.presenter.ProductSkuResponseFormatter;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.port.in.ProductSkuInputBoundary;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@EnableMethodSecurity
@RequestMapping("/product/sku")
@Tag(name = "Produto")
public class ProductSkuController {

  private final ProductSkuInputBoundary productSkuInputBoundary;
  private final ProductSkuResponseFormatter productSkuResponseFormatter;

  public ProductSkuController(
      ProductSkuInputBoundary productSkuInputBoundary,
      ProductSkuResponseFormatter productSkuResponseFormatter) {
    this.productSkuInputBoundary = productSkuInputBoundary;
    this.productSkuResponseFormatter = productSkuResponseFormatter;
  }

  @GetMapping
  public ResponseEntity<?> listProductsSku(
      @Nullable ProductFilterDTO filter,
      @RequestParam(name = "cursor", required = false) String cursor,
      @RequestParam(name = "size", defaultValue = "15") @Max(50) @Min(1) int size) {

    OrderCursor orderCursor = cursor == null || cursor.isBlank() ? null : CursorUtil.decode(cursor);
    ProductSkuListView result = productSkuInputBoundary.list(filter, orderCursor, size);

    return ResponseEntity.ok().body(productSkuResponseFormatter.formatHttpResponse(result));
  }
}
