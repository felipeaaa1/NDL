package com.ndlcommerce.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.exception.GlobalExceptionHandler;
import com.ndlcommerce.adapters.in.web.exception.ProductExceptionHandler;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.exception.ProductAlreadyExistsException;
import com.ndlcommerce.application.exception.ProductBusinessException;
import com.ndlcommerce.application.port.in.ProductInputBoundary;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class ProductExceptionHandlerContractTest {

  private static final String PRODUCT_ERROR_MESSAGE =
      "Nome do produto não é válido, Nome deve ter no mínimo 3 e no max 200 letras";

  private ProductInputBoundary productInputBoundary;
  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    productInputBoundary = mock(ProductInputBoundary.class);
    mockMvc =
        MockMvcBuilders.standaloneSetup(new ProductController(productInputBoundary))
            .setControllerAdvice(
                new ProductExceptionHandler(),
                new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes()))
            .build();
  }

  @Test
  void givenProductBusinessException_whenRequestProduct_thenReturnSame406Contract()
      throws Exception {
    when(productInputBoundary.list(any(ProductFilterDTO.class), eq(0), eq(15)))
        .thenThrow(new ProductBusinessException(PRODUCT_ERROR_MESSAGE));

    mockMvc
        .perform(get("/product"))
        .andExpect(status().isNotAcceptable())
        .andExpect(jsonPath("$.status").value(406))
        .andExpect(jsonPath("$.message").value(PRODUCT_ERROR_MESSAGE))
        .andExpect(jsonPath("$.errors").isEmpty());
  }

  @Test
  void givenDuplicateProductException_whenRequestProduct_thenReturnSame409Contract()
      throws Exception {
    when(productInputBoundary.list(any(ProductFilterDTO.class), eq(0), eq(15)))
        .thenThrow(new ProductAlreadyExistsException("Produto Já cadastrado"));

    mockMvc
        .perform(get("/product"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").value("Produto Já cadastrado"))
        .andExpect(jsonPath("$.errors").isEmpty());
  }

  @Test
  void givenMissingProduct_whenGetById_thenKeepGlobal404Contract() throws Exception {
    UUID productId = UUID.randomUUID();
    when(productInputBoundary.getById(productId))
        .thenThrow(new NoSuchElementException("Product not found"));

    mockMvc
        .perform(get("/product/{id}", productId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("Product not found"))
        .andExpect(jsonPath("$.errors").isEmpty());
  }

  @Test
  void givenInvalidPageSize_whenGetProducts_thenKeepGlobalValidationContract() throws Exception {
    mockMvc
        .perform(get("/product").param("size", "51"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").value("Validation failure"));
  }
}
