package com.ndlcommerce;

import static org.assertj.core.api.Assertions.assertThat;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.service.BrandRegisterInteractor;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;

class NdlCommerceScannerTest {

  @Test
  void shouldExcludeRequestDtosAndIncludeServices() throws IOException {
    var factory = new SimpleMetadataReaderFactory();
    var filter = NdlCommerceApplication.removeModelAndEntitiesFilter();

    assertThat(
            filter.match(factory.getMetadataReader(CategoryDbRequestDTO.class.getName()), factory))
        .isFalse();
    assertThat(
            filter.match(
                factory.getMetadataReader(BrandRegisterInteractor.class.getName()), factory))
        .isTrue();
  }
}
