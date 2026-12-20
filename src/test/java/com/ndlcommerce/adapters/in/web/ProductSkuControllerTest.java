package com.ndlcommerce.adapters.in.web;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.cursor.CursorUtil;
import com.ndlcommerce.adapters.in.web.exception.GlobalExceptionHandler;
import com.ndlcommerce.adapters.in.web.presenter.ProductSkuResponseFormatter;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.port.in.ProductSkuInputBoundary;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class ProductSkuControllerTest {

  private ProductSkuInputBoundary inputBoundary;
  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    inputBoundary = mock(ProductSkuInputBoundary.class);
    var controller = new ProductSkuController(inputBoundary, new ProductSkuResponseFormatter());
    var exceptionHandler =
        new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes());
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(exceptionHandler).build();
  }

  @Test
  void givenNoCursor_whenList_thenPassNullCursorAndDefaultSize() throws Exception {
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(15)))
        .thenReturn(new ProductSkuListView(List.of(), null));

    mockMvc
        .perform(get("/product/sku"))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data")
                .isArray())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.nextCursor")
                .value(nullValue()));
  }

  @Test
  void givenInvalidCursor_whenList_thenReturnBadRequest() throws Exception {
    mockMvc
        .perform(get("/product/sku").param("cursor", "invalid"))
        .andExpect(status().isBadRequest())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message")
                .value("Invalid cursor"))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.trace")
                .doesNotExist());
  }

  @Test
  void givenNextCursorFromFirstPage_whenList_thenDecodeSameCursorForSecondPage() throws Exception {
    var orderCursor = new OrderCursor(LocalDateTime.of(2026, 9, 10, 10, 0), UUID.randomUUID());
    var nextCursor = CursorUtil.encode(orderCursor);
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(orderCursor), eq(15)))
        .thenReturn(new ProductSkuListView(List.of(), null));

    mockMvc
        .perform(get("/product/sku").param("cursor", nextCursor).param("size", "15"))
        .andExpect(status().isOk());

    verify(inputBoundary).list(any(ProductFilterDTO.class), eq(orderCursor), eq(15));
  }

  @Test
  void givenFilterParameters_whenList_thenForwardAllProductFilters() throws Exception {
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(15)))
        .thenReturn(new ProductSkuListView(List.of(), null));

    mockMvc
        .perform(
            get("/product/sku")
                .param("name", "shoe")
                .param("description", "indoor")
                .param("brand", brandId.toString())
                .param("category", categoryId.toString()))
        .andExpect(status().isOk());

    var filterCaptor = org.mockito.ArgumentCaptor.forClass(ProductFilterDTO.class);
    verify(inputBoundary).list(filterCaptor.capture(), eq(null), eq(15));
    org.assertj.core.api.Assertions.assertThat(filterCaptor.getValue().getName()).isEqualTo("shoe");
    org.assertj.core.api.Assertions.assertThat(filterCaptor.getValue().getDescription())
        .isEqualTo("indoor");
    org.assertj.core.api.Assertions.assertThat(filterCaptor.getValue().getBrand())
        .isEqualTo(brandId);
    org.assertj.core.api.Assertions.assertThat(filterCaptor.getValue().getCategory())
        .isEqualTo(categoryId);
  }

  @Test
  void givenResultsWithNextPage_whenList_thenSerializeDataAndEncodedCursor() throws Exception {
    var item =
        new ProductSkuResponseDTO(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "Shoe",
            "shoe",
            java.math.BigDecimal.TEN,
            null,
            LocalDateTime.of(2026, 9, 10, 10, 0),
            true);
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(15)))
        .thenReturn(
            new ProductSkuListView(List.of(item), new OrderCursor(item.createdAt(), item.skuId())));

    mockMvc
        .perform(get("/product/sku"))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.data[0].skuId")
                .value(item.skuId().toString()))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.nextCursor")
                .isNotEmpty());
  }

  @Test
  void givenSizeOutsideApiLimit_whenList_thenReturnBadRequest() throws Exception {
    mockMvc.perform(get("/product/sku").param("size", "0")).andExpect(status().isBadRequest());
    mockMvc.perform(get("/product/sku").param("size", "51")).andExpect(status().isBadRequest());
  }

  @Test
  void givenBoundarySizes_whenList_thenAcceptOneAndFifty() throws Exception {
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(1)))
        .thenReturn(new ProductSkuListView(List.of(), null));
    when(inputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(50)))
        .thenReturn(new ProductSkuListView(List.of(), null));

    mockMvc.perform(get("/product/sku").param("size", "1")).andExpect(status().isOk());
    mockMvc.perform(get("/product/sku").param("size", "50")).andExpect(status().isOk());
  }
}
