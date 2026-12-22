package com.ndlcommerce.adapters.out.persistence.jpa.category;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class CategoryPersistenceAdapterTest {

  private final JpaCategoryRepository repository = mock(JpaCategoryRepository.class);
  private final CurrentUserProvider currentUser = mock(CurrentUserProvider.class);
  private final CategoryPersistenceAdapter adapter =
      new CategoryPersistenceAdapter(repository, currentUser);
  private final UUID userId = UUID.randomUUID();
  private final LocalDateTime createdAt = LocalDateTime.of(2026, 8, 12, 10, 0);

  private CategoryJpaEntity existing(UUID parentId) {
    var category = new CategoryJpaEntity("Original", parentId, userId);
    category.setId(UUID.randomUUID());
    category.setCreatedAt(createdAt);
    return category;
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void givenParentOrNoParent_whenSave_thenPreserveParentAndAudit(boolean hasParent) {
    UUID parentId = hasParent ? UUID.randomUUID() : null;
    when(currentUser.getCurrentUserId()).thenReturn(userId);
    when(repository.save(any(CategoryJpaEntity.class)))
        .thenAnswer(
            invocation -> {
              CategoryJpaEntity category = invocation.getArgument(0);
              category.setId(UUID.randomUUID());
              category.setCreatedAt(createdAt);
              return category;
            });

    CategoryGatewayResponseDTO result =
        adapter.save(new CategoryDbRequestDTO("Electronics", parentId));

    ArgumentCaptor<CategoryJpaEntity> captor = ArgumentCaptor.forClass(CategoryJpaEntity.class);
    verify(repository).save(captor.capture());
    assertThat(captor.getValue().getParentId()).isEqualTo(parentId);
    assertThat(captor.getValue().getCreatedBy()).isEqualTo(userId);
    assertThat(captor.getValue().getActive()).isTrue();
    assertThat(result)
        .isEqualTo(
            new CategoryGatewayResponseDTO(
                captor.getValue().getId(), "Electronics", parentId, createdAt));
  }

  @Test
  void givenMissingUser_whenSave_thenFailWithoutPersisting() {
    assertThatNullPointerException()
        .isThrownBy(() -> adapter.save(new CategoryDbRequestDTO("Electronics", null)))
        .withMessage("Current user not found");
    verify(repository, never()).save(any());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void givenParentOrNull_whenUpdate_thenPreserveExistingOrApplyNewParent(boolean changeParent) {
    UUID originalParent = UUID.randomUUID();
    UUID requestedParent = changeParent ? UUID.randomUUID() : null;
    CategoryJpaEntity category = existing(originalParent);
    when(repository.findByIdAndActiveTrue(category.getId())).thenReturn(Optional.of(category));
    when(repository.save(category)).thenReturn(category);
    when(currentUser.getCurrentUserId()).thenReturn(userId);

    CategoryGatewayResponseDTO result =
        adapter.update(category.getId(), new CategoryDbRequestDTO("Updated", requestedParent));

    assertThat(category.getUpdatedBy()).isEqualTo(userId);
    assertThat(category.getCreatedBy()).isEqualTo(userId);
    assertThat(category.getCreatedAt()).isEqualTo(createdAt);
    assertThat(result.parentId()).isEqualTo(changeParent ? requestedParent : originalParent);
    assertThat(result.name()).isEqualTo("Updated");
    verify(repository).save(category);
  }

  @Test
  void givenExistingCategory_whenDelete_thenDeactivateAndAudit() {
    CategoryJpaEntity category = existing(null);
    when(repository.findByIdAndActiveTrue(category.getId())).thenReturn(Optional.of(category));
    when(currentUser.getCurrentUserId()).thenReturn(userId);

    adapter.delete(category.getId());

    assertThat(category.getActive()).isFalse();
    assertThat(category.getUpdatedBy()).isEqualTo(userId);
    verify(repository).save(category);
    verify(repository, never()).delete(any());
  }

  @Test
  void givenInactiveOrMissingCategory_whenGetById_thenReturnEmpty() {
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndActiveTrue(id)).thenReturn(Optional.empty());

    assertThat(adapter.getById(id)).isEmpty();
    verify(repository, never()).findById(any());
  }

  @Test
  void givenActiveCategory_whenGetById_thenReturnDto() {
    CategoryJpaEntity category = existing(null);
    when(repository.findByIdAndActiveTrue(category.getId())).thenReturn(Optional.of(category));

    assertThat(adapter.getById(category.getId()))
        .contains(new CategoryGatewayResponseDTO(category.getId(), "Original", null, createdAt));
  }

  @Test
  void givenInactiveOrMissingCategory_whenUpdate_thenReturnNullWithoutSaving() {
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndActiveTrue(id)).thenReturn(Optional.empty());

    assertThat(adapter.update(id, new CategoryDbRequestDTO("Updated", null))).isNull();
    verify(repository, never()).save(any());
  }

  @Test
  void givenInactiveOrMissingCategory_whenDelete_thenDoNothing() {
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndActiveTrue(id)).thenReturn(Optional.empty());

    adapter.delete(id);

    verify(repository, never()).save(any());
  }

  @Test
  void givenFiltersAndPage_whenList_thenQueryActiveCategoriesAndPreserveMetadata() {
    UUID parentId = UUID.randomUUID();
    CategoryJpaEntity category = existing(parentId);
    Pageable requestedPage = PageRequest.of(1, 2);
    when(repository.findAll(any(Example.class), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(category), requestedPage, 5));

    var result = adapter.list(new CategoryDbRequestDTO("Orig", parentId), 1, 2);

    verify(repository)
        .findAll(
            argThat(
                (Example<CategoryJpaEntity> example) ->
                    example.getProbe().getName().equals("Orig")
                        && example.getProbe().getParentId().equals(parentId)
                        && example.getProbe().getActive()),
            eq(requestedPage));
    assertThat(result.getContent())
        .containsExactly(
            new CategoryGatewayResponseDTO(category.getId(), "Original", parentId, createdAt));
    assertThat(result.getPage()).isEqualTo(1);
    assertThat(result.getSize()).isEqualTo(2);
    assertThat(result.getTotalElements()).isEqualTo(5);
    assertThat(result.getTotalPages()).isEqualTo(3);
    assertThat(result.isFirst()).isFalse();
    assertThat(result.isLast()).isFalse();
  }
}
