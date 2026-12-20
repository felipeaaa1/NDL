package com.ndlcommerce.adapters.in.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.exception.GlobalExceptionHandler;
import com.ndlcommerce.adapters.in.web.exception.ProductExceptionHandler;
import com.ndlcommerce.adapters.in.web.presenter.ProductResponseFormatter;
import com.ndlcommerce.adapters.out.persistence.jpa.product.ProductJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.product.ProductJpaRepository;
import com.ndlcommerce.adapters.out.persistence.jpa.product.ProductPersistenceAdapter;
import com.ndlcommerce.adapters.out.persistence.jpa.productSku.ProductSkuJpaRepository;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.application.service.ProductRegisterInteractor;
import com.ndlcommerce.domain.factory.interfaces.ProductFactory;
import com.ndlcommerce.domain.factory.interfaces.ProductSkuFactory;
import com.ndlcommerce.domain.model.interfaces.Product;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class ProductUpdateExceptionHttpContractTest {

  @Test
  void givenProductMissingDuringAdapterUpdate_whenPutProduct_thenKeep406Contract()
      throws Exception {
    UUID productId = UUID.randomUUID();
    ProductJpaRepository repository = mock(ProductJpaRepository.class);
    ProductJpaEntity existingProduct = new ProductJpaEntity();
    existingProduct.setId(productId);
    existingProduct.setCreatedAt(LocalDateTime.of(2026, 12, 19, 10, 0));
    when(repository.findByIdAndActive(productId, true)).thenReturn(Optional.of(existingProduct));
    when(repository.existsByNameAndIdNotAndActive(null, productId, true)).thenReturn(false);
    when(repository.findById(productId)).thenReturn(Optional.empty());

    Product product = mock(Product.class);
    when(product.getName()).thenReturn(null);
    ProductFactory productFactory = mock(ProductFactory.class);
    when(productFactory.create(null, null)).thenReturn(product);

    var persistenceAdapter =
        new ProductPersistenceAdapter(
            repository, mock(ProductSkuJpaRepository.class), mock(CurrentUserProvider.class));
    var interactor =
        new ProductRegisterInteractor(
            persistenceAdapter,
            new ProductResponseFormatter(),
            productFactory,
            mock(ProductSkuFactory.class),
            mock(BrandRepositoryPort.class),
            mock(CategoryRegisterDsGateway.class));
    var controller = new ProductController(interactor);
    GlobalExceptionHandler globalExceptionHandler =
        new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes());
    MockMvc mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new ProductExceptionHandler(), globalExceptionHandler)
            .build();

    mockMvc
        .perform(put("/product/{id}", productId).contentType("application/json").content("{}"))
        .andExpect(status().isNotAcceptable())
        .andExpect(jsonPath("$.status").value(406))
        .andExpect(jsonPath("$.message").value("Product not found"))
        .andExpect(jsonPath("$.errors").isEmpty());
  }
}
