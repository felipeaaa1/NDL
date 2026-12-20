package com.ndlcommerce.adapters.in.web.presenter;

import static org.assertj.core.api.Assertions.assertThat;

import com.ndlcommerce.adapters.in.web.cursor.CursorUtil;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.model.SliceResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProductSkuResponseFormatterTest {

  private final ProductSkuResponseFormatter formatter = new ProductSkuResponseFormatter();

  @Test
  void givenFullPage_whenPrepareView_thenEncodeCursorFromLastItem() {
    var first = response(UUID.randomUUID(), LocalDateTime.of(2026, 9, 10, 10, 0));
    var last = response(UUID.randomUUID(), LocalDateTime.of(2026, 9, 10, 10, 1));

    var view = formatter.prepareListSuccessView(SliceResult.of(List.of(first, last), 0, 2, true));

    assertThat(view.items()).isEqualTo(List.of(first, last));
    assertThat(view.nextCursor()).isEqualTo(new OrderCursor(last.createdAt(), last.skuId()));
    var result = formatter.formatHttpResponse(view);
    var nextCursor = (String) result.get("nextCursor");
    assertThat(nextCursor).isNotBlank().doesNotContain("=");
    assertThat(CursorUtil.decode(nextCursor))
        .isEqualTo(new OrderCursor(last.createdAt(), last.skuId()));
  }

  @Test
  void givenLastPage_whenPrepareView_thenKeepItemsAndReturnNullCursor() {
    var item = response(UUID.randomUUID(), LocalDateTime.of(2026, 9, 10, 10, 0));

    var view = formatter.prepareListSuccessView(SliceResult.of(List.of(item), 0, 1, false));
    var result = formatter.formatHttpResponse(view);

    assertThat(view.items()).isEqualTo(List.of(item));
    assertThat(view.nextCursor()).isNull();
    assertThat(result.get("data")).isEqualTo(List.of(item));
    assertThat(result.get("nextCursor")).isNull();
  }

  private ProductSkuResponseDTO response(UUID id, LocalDateTime createdAt) {
    return new ProductSkuResponseDTO(
        id, UUID.randomUUID(), "Shoe", "shoe", BigDecimal.TEN, null, createdAt, true);
  }
}
