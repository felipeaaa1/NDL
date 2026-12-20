package com.ndlcommerce.adapters.in.web;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.exception.GlobalExceptionHandler;
import com.ndlcommerce.adapters.in.web.presenter.ProductResponseFormatter;
import com.ndlcommerce.application.dto.brand.BrandGatewayResponseDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.port.in.ProductInputBoundary;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.port.out.ProductRegisterDsGateway;
import com.ndlcommerce.application.service.ProductRegisterInteractor;
import com.ndlcommerce.domain.factory.interfaces.ProductFactory;
import com.ndlcommerce.domain.factory.interfaces.ProductSkuFactory;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class ProductControllerNullSkuRegressionTest {

  @Test
  void givenMissingBrandAndNullSku_whenCreate_thenReturnNotFoundBeforeReadingSku()
      throws Exception {
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    BrandRepositoryPort brandRepository = mock(BrandRepositoryPort.class);
    CategoryRegisterDsGateway categoryGateway = mock(CategoryRegisterDsGateway.class);
    ProductRegisterDsGateway productGateway = mock(ProductRegisterDsGateway.class);
    when(brandRepository.getById(brandId)).thenReturn(Optional.empty());

    MockMvc mockMvc =
        mockMvc(
            new ProductRegisterInteractor(
                productGateway,
                new ProductResponseFormatter(),
                mock(ProductFactory.class),
                mock(ProductSkuFactory.class),
                brandRepository,
                categoryGateway));

    mockMvc
        .perform(
            post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request(brandId, categoryId)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("UUID da Marca fornecida não foi encontrado"));

    verify(brandRepository).getById(brandId);
    verifyNoInteractions(categoryGateway, productGateway);
  }

  @Test
  void givenExistingBrandAndNullSku_whenCreate_thenPreserveFailureAtSkuProcessing()
      throws Exception {
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    BrandRepositoryPort brandRepository = mock(BrandRepositoryPort.class);
    CategoryRegisterDsGateway categoryGateway = mock(CategoryRegisterDsGateway.class);
    ProductRegisterDsGateway productGateway = mock(ProductRegisterDsGateway.class);
    when(brandRepository.getById(brandId))
        .thenReturn(Optional.of(mock(BrandGatewayResponseDTO.class)));
    when(categoryGateway.getById(categoryId))
        .thenReturn(Optional.of(mock(CategoryGatewayResponseDTO.class)));

    MockMvc mockMvc =
        mockMvc(
            new ProductRegisterInteractor(
                productGateway,
                new ProductResponseFormatter(),
                mock(ProductFactory.class),
                mock(ProductSkuFactory.class),
                brandRepository,
                categoryGateway));

    mockMvc
        .perform(
            post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request(brandId, categoryId)))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500));

    verify(brandRepository).getById(brandId);
    verify(categoryGateway).getById(categoryId);
    verifyNoInteractions(productGateway);
  }

  private MockMvc mockMvc(ProductInputBoundary inputBoundary) {
    GlobalExceptionHandler exceptionHandler =
        new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes());
    return MockMvcBuilders.standaloneSetup(new ProductController(inputBoundary))
        .setControllerAdvice(exceptionHandler)
        .build();
  }

  private String request(UUID brandId, UUID categoryId) {
    return """
        {
          "name": "Notebook",
          "description": "Notebook para estudo",
          "brand": "%s",
          "category": "%s",
          "productSkuRequestDTO": [null]
        }
        """
        .formatted(brandId, categoryId);
  }
}
