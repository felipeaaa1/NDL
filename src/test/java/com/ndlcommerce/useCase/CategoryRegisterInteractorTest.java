package com.ndlcommerce.useCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.dto.category.CategoryRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.out.CategoryPresenter;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.service.CategoryRegisterInteractor;
import com.ndlcommerce.domain.factory.interfaces.CategoryFactory;
import com.ndlcommerce.domain.model.implementation.CommonCategory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CategoryRegisterInteractorTest {

  private CategoryRegisterDsGateway gateway;
  private CategoryPresenter presenter;
  private CategoryFactory factory;
  private CategoryRegisterInteractor interactor;

  @BeforeEach
  void setUp() {
    gateway = mock(CategoryRegisterDsGateway.class);
    presenter = mock(CategoryPresenter.class);
    factory = mock(CategoryFactory.class);
    interactor = new CategoryRegisterInteractor(gateway, presenter, factory);
  }

  private CategoryGatewayResponseDTO response(UUID id, UUID parentId) {
    return new CategoryGatewayResponseDTO(
        id, "Electronics", parentId, LocalDateTime.of(2026, 1, 2, 3, 4, 5));
  }

  private void assertMapped(CategoryResponseDTO actual, CategoryGatewayResponseDTO expected) {
    assertThat(actual.getId()).isEqualTo(expected.id());
    assertThat(actual.getName()).isEqualTo(expected.name());
    assertThat(actual.getParentId()).isEqualTo(expected.parentId());
    assertThat(actual.getCreatedAt()).isEqualTo(expected.createdAt().toString());
  }

  @Test
  void givenValidCategoryWithoutParent_whenCreate_thenSaveAndPresent() {
    var saved = response(UUID.randomUUID(), null);
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));
    when(gateway.save(any())).thenReturn(saved);
    when(presenter.prepareSuccessView(any(CategoryResponseDTO.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CategoryResponseDTO result = interactor.create(new CategoryRequestDTO("Electronics", null));
    assertMapped(result, saved);

    verify(gateway).save(new CategoryDbRequestDTO("Electronics", null));
    verify(gateway, never()).existsById(any());
    verify(presenter).prepareSuccessView(result);
    verify(presenter, never()).prepareFailView(any());
  }

  @Test
  void givenExistingParent_whenCreate_thenSaveItsId() {
    UUID parentId = UUID.randomUUID();
    var saved = response(UUID.randomUUID(), parentId);
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));
    when(gateway.existsById(parentId)).thenReturn(true);
    when(gateway.save(any())).thenReturn(saved);
    when(presenter.prepareSuccessView(any(CategoryResponseDTO.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CategoryResponseDTO result = interactor.create(new CategoryRequestDTO("Electronics", parentId));
    assertMapped(result, saved);

    verify(gateway).existsById(parentId);
    verify(gateway).save(new CategoryDbRequestDTO("Electronics", parentId));
    verify(presenter).prepareSuccessView(result);
  }

  @Test
  void givenMissingParent_whenCreate_thenFailWithoutSaving() {
    UUID parentId = UUID.randomUUID();
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));

    interactor.create(new CategoryRequestDTO("Electronics", parentId));

    verify(gateway).existsById(parentId);
    verify(presenter).prepareFailView("ParentNotFound");
    verify(gateway, never()).save(any());
    verify(presenter, never()).prepareSuccessView(any());
  }

  @Test
  void givenInvalidName_whenCreate_thenFailWithoutCheckingOrSaving() {
    when(factory.create("A")).thenReturn(new CommonCategory("A"));

    interactor.create(new CategoryRequestDTO("A", null));

    verify(presenter).prepareFailView("NameNotValid");
    verifyNoInteractions(gateway);
  }

  @Test
  void givenDuplicateName_whenCreate_thenFailWithoutSaving() {
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));
    when(gateway.existsByName("Electronics")).thenReturn(true);

    interactor.create(new CategoryRequestDTO("Electronics", null));

    verify(presenter).prepareFailView("ExistByName");
    verify(gateway, never()).save(any());
    verify(gateway, never()).existsById(any());
  }

  @Test
  void givenMissingId_whenGet_thenPresentNotFound() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());

    interactor.getById(id);

    verify(presenter).prepareFailView("NotFound");
    verify(presenter, never()).prepareSuccessView(any());
  }

  @Test
  void givenExistingId_whenGet_thenPresentCategory() {
    UUID id = UUID.randomUUID();
    var found = response(id, null);
    when(gateway.getById(id)).thenReturn(Optional.of(found));
    when(presenter.prepareSuccessView(any(CategoryResponseDTO.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CategoryResponseDTO result = interactor.getById(id);
    assertMapped(result, found);
    verify(presenter).prepareSuccessView(result);
  }

  @Test
  void givenFilterAndPage_whenList_thenForwardValuesAndPresentResult() {
    UUID parentId = UUID.randomUUID();
    var category = response(UUID.randomUUID(), parentId);
    var page = new PaginatedResult<>(List.of(category), 2, 5, 12, 3, false, true);
    when(gateway.list(new CategoryDbRequestDTO("Elect", parentId), 2, 5)).thenReturn(page);
    when(presenter.prepareListSuccessView(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    PaginatedResult<CategoryResponseDTO> result =
        interactor.list(new CategoryRequestDTO("Elect", parentId), 2, 5);
    assertThat(result.getContent()).hasSize(1);
    assertMapped(result.getContent().getFirst(), category);
    assertThat(result.getPage()).isEqualTo(2);
    assertThat(result.getSize()).isEqualTo(5);
    assertThat(result.getTotalElements()).isEqualTo(12);
    assertThat(result.getTotalPages()).isEqualTo(3);
    assertThat(result.isFirst()).isFalse();
    assertThat(result.isLast()).isTrue();
    verify(gateway).list(new CategoryDbRequestDTO("Elect", parentId), 2, 5);
    verify(presenter).prepareListSuccessView(result);
  }

  @Test
  void givenNullFilter_whenList_thenForwardNullFields() {
    when(gateway.list(new CategoryDbRequestDTO(null, null), 0, 10))
        .thenReturn(new PaginatedResult<>(List.of(), 0, 10, 0, 0, true, true));
    interactor.list(null, 0, 10);
    verify(gateway).list(new CategoryDbRequestDTO(null, null), 0, 10);
  }

  @Test
  void givenNullPageFromGateway_whenList_thenPassNullToPresenter() {
    when(gateway.list(new CategoryDbRequestDTO(null, null), 0, 10)).thenReturn(null);

    interactor.list(null, 0, 10);

    verify(presenter).prepareListSuccessView(null);
  }

  @Test
  void givenExistingCategory_whenUpdate_thenSaveAndPresent() {
    UUID id = UUID.randomUUID();
    UUID parentId = UUID.randomUUID();
    var updated = response(id, parentId);
    when(gateway.getById(id)).thenReturn(Optional.of(response(id, null)));
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));
    when(gateway.update(id, new CategoryDbRequestDTO("Electronics", parentId))).thenReturn(updated);
    when(presenter.prepareSuccessView(any(CategoryResponseDTO.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CategoryResponseDTO result =
        interactor.updateCategory(id, new CategoryRequestDTO("Electronics", parentId));
    assertMapped(result, updated);
    verify(gateway).update(id, new CategoryDbRequestDTO("Electronics", parentId));
    verify(presenter).prepareSuccessView(result);
  }

  @Test
  void givenNullUpdateFromGateway_whenUpdate_thenPassNullToPresenter() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(response(id, null)));
    when(factory.create("Electronics")).thenReturn(new CommonCategory("Electronics"));
    when(gateway.update(id, new CategoryDbRequestDTO("Electronics", null))).thenReturn(null);

    interactor.updateCategory(id, new CategoryRequestDTO("Electronics", null));

    verify(presenter).prepareSuccessView(null);
  }

  @Test
  void givenMissingCategory_whenUpdate_thenFailWithoutUpdating() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());

    interactor.updateCategory(id, new CategoryRequestDTO("Electronics", null));

    verify(presenter).prepareFailView("NotFound");
    verify(gateway, never()).update(any(), any());
    verifyNoInteractions(factory);
  }

  @Test
  void givenDuplicateName_whenUpdate_thenFailWithoutUpdating() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(response(id, null)));
    when(gateway.existsByNameAndNotId("Electronics", id)).thenReturn(true);

    interactor.updateCategory(id, new CategoryRequestDTO("Electronics", null));

    verify(presenter).prepareFailView("ExistByName");
    verify(gateway, never()).update(any(), any());
  }

  @Test
  void givenInvalidName_whenUpdate_thenFailWithoutUpdating() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(response(id, null)));
    when(factory.create("A")).thenReturn(new CommonCategory("A"));

    interactor.updateCategory(id, new CategoryRequestDTO("A", null));

    verify(presenter).prepareFailView("NameNotValid");
    verify(gateway, never()).update(any(), any());
  }

  @Test
  void givenExistingCategory_whenDelete_thenDeleteAndPresentSuccess() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.of(response(id, null)));

    interactor.deleteCategory(id);

    verify(gateway).delete(id);
    verify(presenter).prepareSuccessView(null);
  }

  @Test
  void givenMissingCategory_whenDelete_thenFailWithoutDeleting() {
    UUID id = UUID.randomUUID();
    when(gateway.getById(id)).thenReturn(Optional.empty());

    interactor.deleteCategory(id);

    verify(presenter).prepareFailView("NotFound");
    verify(gateway, never()).delete(any());
    verifyNoMoreInteractions(presenter);
  }
}
