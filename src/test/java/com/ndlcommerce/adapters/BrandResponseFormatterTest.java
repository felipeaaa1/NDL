package com.ndlcommerce.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ndlcommerce.adapters.persistence.brand.BrandResponseFormatter;
import com.ndlcommerce.application.dto.brand.BrandResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.config.exception.EntityAlreadyExistsException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BrandResponseFormatterTest {

  private BrandResponseFormatter brandResponseFormatter;

  @BeforeEach
  void setup() {
    this.brandResponseFormatter = new BrandResponseFormatter();
  }

  @Test
  void givenIsoDate_whenPrepareSuccessView_thenFormatDate() {
    BrandResponseDTO response =
        new BrandResponseDTO(UUID.randomUUID(), "Nike", "2020-12-20T03:00:00.000");

    BrandResponseDTO formatted = brandResponseFormatter.prepareSuccessView(response);

    assertThat(formatted.getCreatedAt()).isEqualTo("20/12/2020 03:00");
  }

  @Test
  void givenPaginatedResult_whenPrepareListSuccessView_thenFormatAllDates() {
    BrandResponseDTO response =
        new BrandResponseDTO(UUID.randomUUID(), "Adidas", "2020-12-20T03:00:00.000");

    PaginatedResult<BrandResponseDTO> page =
        new PaginatedResult<>(List.of(response), 0, 10, 1, 1, true, true);

    PaginatedResult<BrandResponseDTO> formatted =
        brandResponseFormatter.prepareListSuccessView(page);

    assertThat(formatted.getContent()).hasSize(1);
    assertThat(formatted.getContent().get(0).getCreatedAt()).isEqualTo("20/12/2020 03:00");
  }

  @Test
  void givenNullResponse_whenPrepareSuccessView_thenReturnNull() {
    assertThat(brandResponseFormatter.prepareSuccessView(null)).isNull();
  }

  @Test
  void givenNullList_whenPrepareListSuccessView_thenReturnEmptyPage() {
    PaginatedResult<BrandResponseDTO> result = brandResponseFormatter.prepareListSuccessView(null);

    assertThat(result.getContent()).isEmpty();
    assertThat(result.getTotalElements()).isZero();
  }

  @Test
  void givenNotFoundError_whenPrepareFailView_thenThrowNoSuchElementException() {
    assertThatThrownBy(() -> brandResponseFormatter.prepareFailView("NotFound"))
        .isInstanceOf(java.util.NoSuchElementException.class);
  }

  @Test
  void givenNameNotValidError_whenPrepareFailView_thenThrowBusinessException() {
    assertThatThrownBy(() -> brandResponseFormatter.prepareFailView("NameNotValid"))
        .isInstanceOf(com.ndlcommerce.config.exception.BusinessException.class);
  }

  @Test
  void givenUnknownError_whenPrepareFailView_thenThrowRuntimeException() {
    assertThatThrownBy(() -> brandResponseFormatter.prepareFailView("Other"))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("Other");
  }

  @Test
  void givenExistByNameError_whenPrepareFailView_thenThrowEntityAlreadyExistsException() {
    assertThatThrownBy(() -> brandResponseFormatter.prepareFailView("ExistByName"))
        .isInstanceOf(EntityAlreadyExistsException.class);
  }
}
