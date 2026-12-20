package com.ndlcommerce.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.NdlCommerceApplication;
import com.ndlcommerce.TestConfig;
import com.ndlcommerce.adapters.in.web.exception.ProductExceptionHandler;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.exception.ProductBusinessException;
import com.ndlcommerce.application.port.in.ProductInputBoundary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    classes = {
      NdlCommerceApplication.class,
      TestConfig.class,
      ProductExceptionHandlerSpringContextTest.ExceptionTestConfiguration.class
    })
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductExceptionHandlerSpringContextTest {

  private static final String PRODUCT_ERROR_MESSAGE =
      "Nome do produto não é válido, Nome deve ter no mínimo 3 e no max 200 letras";

  @Autowired private MockMvc mockMvc;
  @Autowired private ProductExceptionHandler productExceptionHandler;

  @Test
  void givenProductException_whenHandledInApplicationContext_thenAdvicePrecedesGlobalHandler()
      throws Exception {
    mockMvc
        .perform(get("/product"))
        .andExpect(status().isNotAcceptable())
        .andExpect(jsonPath("$.status").value(406))
        .andExpect(jsonPath("$.message").value(PRODUCT_ERROR_MESSAGE))
        .andExpect(jsonPath("$.errors").isEmpty());
  }

  @TestConfiguration
  static class ExceptionTestConfiguration {

    @Bean
    @Primary
    ProductInputBoundary productInputBoundaryForExceptionTest() {
      ProductInputBoundary boundary = mock(ProductInputBoundary.class);
      when(boundary.list(any(ProductFilterDTO.class), eq(0), eq(15)))
          .thenThrow(new ProductBusinessException(PRODUCT_ERROR_MESSAGE));
      return boundary;
    }
  }
}
