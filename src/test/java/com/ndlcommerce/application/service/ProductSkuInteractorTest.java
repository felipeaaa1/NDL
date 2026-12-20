package com.ndlcommerce.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.dto.productSku.ProductSkuQuery;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.ProductSkuPresenter;
import com.ndlcommerce.application.port.out.ProductSkuRegisterDsGateway;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ProductSkuInteractorTest {

  @Test
  void givenNullFilter_whenList_thenUseEmptyRequestAndDelegatePagination() {
    var gateway = mock(ProductSkuRegisterDsGateway.class);
    var presenter = mock(ProductSkuPresenter.class);
    var interactor = new ProductSkuInteractor(gateway, presenter);

    SliceResult<ProductSkuResponseDTO> gatewayResult = SliceResult.of(List.of(), 0, 15, false);
    ProductSkuListView presenterResult = new ProductSkuListView(List.of(), null);
    when(gateway.list(any(ProductSkuQuery.class), eq(null), eq(15))).thenReturn(gatewayResult);
    when(presenter.prepareListSuccessView(gatewayResult)).thenReturn(presenterResult);

    var result = interactor.list(null, null, 15);
    var requestCaptor = ArgumentCaptor.forClass(ProductSkuQuery.class);

    verify(gateway).list(requestCaptor.capture(), eq(null), eq(15));
    verify(presenter).prepareListSuccessView(gatewayResult);
    assertThat(requestCaptor.getValue()).isEqualTo(new ProductSkuQuery(null, null, null, null));
    assertThat(result).isSameAs(presenterResult);
  }

  @Test
  void givenFilter_whenList_thenMapFilterFieldsToApplicationQuery() {
    var gateway = mock(ProductSkuRegisterDsGateway.class);
    var presenter = mock(ProductSkuPresenter.class);
    var interactor = new ProductSkuInteractor(gateway, presenter);
    var filter = new ProductFilterDTO();
    filter.setName("shoe");
    filter.setDescription("indoor");
    filter.setBrand(UUID.randomUUID());
    filter.setCategory(UUID.randomUUID());
    SliceResult<ProductSkuResponseDTO> result = SliceResult.of(List.of(), 0, 15, false);
    when(gateway.list(any(ProductSkuQuery.class), eq(null), eq(15))).thenReturn(result);
    when(presenter.prepareListSuccessView(result))
        .thenReturn(new ProductSkuListView(List.of(), null));

    interactor.list(filter, null, 15);

    var requestCaptor = ArgumentCaptor.forClass(ProductSkuQuery.class);
    verify(gateway).list(requestCaptor.capture(), eq(null), eq(15));
    assertThat(requestCaptor.getValue())
        .isEqualTo(new ProductSkuQuery("shoe", "indoor", filter.getBrand(), filter.getCategory()));
  }
}
