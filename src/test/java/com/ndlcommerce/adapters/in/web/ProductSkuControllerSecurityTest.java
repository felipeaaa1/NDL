package com.ndlcommerce.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.presenter.ProductSkuResponseFormatter;
import com.ndlcommerce.adapters.in.web.security.TokenService;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.productSku.ProductSkuListView;
import com.ndlcommerce.application.port.in.ProductSkuInputBoundary;
import com.ndlcommerce.application.port.in.UserAuthenticationInputBoundary;
import com.ndlcommerce.config.SecurityConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductSkuController.class)
@Import(SecurityConfiguration.class)
class ProductSkuControllerSecurityTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private ProductSkuInputBoundary productSkuInputBoundary;
  @MockBean private ProductSkuResponseFormatter productSkuResponseFormatter;
  @MockBean private TokenService tokenService;
  @MockBean private UserAuthenticationInputBoundary userAuthentication;

  @Test
  void givenNoAuthentication_whenListSkus_thenAllowPublicRequest() throws Exception {
    ProductSkuListView result = new ProductSkuListView(List.of(), null);
    when(productSkuInputBoundary.list(any(ProductFilterDTO.class), eq(null), eq(15)))
        .thenReturn(result);
    when(productSkuResponseFormatter.formatHttpResponse(result))
        .thenReturn(Map.of("data", List.of()));

    mockMvc.perform(get("/product/sku")).andExpect(status().isOk());
  }
}
