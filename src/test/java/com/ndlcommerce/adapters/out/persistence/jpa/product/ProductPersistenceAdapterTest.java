package com.ndlcommerce.adapters.out.persistence.jpa.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.ndlcommerce.adapters.out.persistence.jpa.productSku.ProductSkuJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.productSku.ProductSkuJpaRepository;
import com.ndlcommerce.application.dto.product.ProductDbRequestDTO;
import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.dto.product.ProductUpdateCommand;
import com.ndlcommerce.application.exception.ProductBusinessException;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.domain.model.implementation.CommonProductSku;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;

class ProductPersistenceAdapterTest {

  private ProductJpaRepository repository;
  private ProductSkuJpaRepository productSkuRepository;
  private CurrentUserProvider currentUserProvider;
  private ProductPersistenceAdapter adapter;

  @BeforeEach
  void setup() {
    repository = mock(ProductJpaRepository.class);
    productSkuRepository = mock(ProductSkuJpaRepository.class);
    currentUserProvider = mock(CurrentUserProvider.class);
    adapter = new ProductPersistenceAdapter(repository, productSkuRepository, currentUserProvider);
  }

  @Test
  void givenNullTextFilters_whenList_thenUseEmptyFiltersAndDeterministicSort() {
    ProductDbRequestDTO request = new ProductDbRequestDTO(null, null, null, null, null, true);
    Pageable returnedPageable = PageRequest.of(1, 2);
    when(repository.findProducts(eq(""), eq(""), eq(null), eq(null), any(Pageable.class)))
        .thenReturn(new SliceImpl<>(List.of(), returnedPageable, false));
    ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

    SliceResult<ProductResponseDTO> result = adapter.list(request, 1, 2);

    verify(repository).findProducts(eq(""), eq(""), eq(null), eq(null), pageableCaptor.capture());
    Pageable pageable = pageableCaptor.getValue();
    assertThat(pageable.getPageNumber()).isEqualTo(1);
    assertThat(pageable.getPageSize()).isEqualTo(2);
    assertThat(pageable.getSort().getOrderFor("createdAt")).isNotNull();
    assertThat(pageable.getSort().getOrderFor("createdAt").getDirection())
        .isEqualTo(Sort.Direction.DESC);
    assertThat(pageable.getSort().getOrderFor("id")).isNotNull();
    assertThat(pageable.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
    assertThat(result.page()).isEqualTo(1);
    assertThat(result.size()).isEqualTo(2);
    assertThat(result.hasNext()).isFalse();
    assertThat(result.nextPage()).isNull();
  }

  @Test
  void givenRepositorySliceWithNextPage_whenList_thenExposeNextPage() {
    ProductDbRequestDTO request = new ProductDbRequestDTO("shoe", "indoor", null, null, null, true);
    Pageable returnedPageable = PageRequest.of(0, 1);
    ProductJpaEntity product = new ProductJpaEntity();
    product.setCreatedAt(LocalDateTime.now());

    when(repository.findProducts(eq("shoe"), eq("indoor"), eq(null), eq(null), any(Pageable.class)))
        .thenReturn(new SliceImpl<>(List.of(product), returnedPageable, true));

    SliceResult<ProductResponseDTO> result = adapter.list(request, 0, 1);

    assertThat(result.hasNext()).isTrue();
    assertThat(result.nextPage()).isEqualTo(1);
  }

  @Test
  void givenProductWithSku_whenSave_thenPersistProductAndSkuLinkedByProductId() {
    UUID userId = UUID.randomUUID();
    UUID productId = UUID.randomUUID();
    LocalDateTime createdAt = LocalDateTime.of(2026, 8, 20, 9, 30);
    ProductJpaEntity savedProduct = new ProductJpaEntity();
    savedProduct.setId(productId);
    savedProduct.setName("Tênis Corre 4");
    savedProduct.setDescription("Tênis para corrida");
    savedProduct.setCreatedAt(createdAt);
    var sku =
        new CommonProductSku(
            "TEN-COR-4-COR-BEG-TAM-41",
            Map.of("cor", "bege", "tamanho", "41"),
            new BigDecimal("499.90"),
            8,
            true);
    ProductDbRequestDTO request =
        new ProductDbRequestDTO(
            "Tênis Corre 4", "Tênis para corrida", null, null, List.of(sku), true);
    when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    when(repository.save(any(ProductJpaEntity.class))).thenReturn(savedProduct);

    ProductResponseDTO result = adapter.save(request);

    ArgumentCaptor<ProductJpaEntity> productCaptor =
        ArgumentCaptor.forClass(ProductJpaEntity.class);
    verify(repository).save(productCaptor.capture());
    assertThat(productCaptor.getValue().getCreatedBy()).isEqualTo(userId);
    verify(repository).flush();
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<ProductSkuJpaEntity>> skuListCaptor = ArgumentCaptor.forClass(List.class);
    verify(productSkuRepository).saveAll(skuListCaptor.capture());
    assertThat(skuListCaptor.getValue()).hasSize(1);
    ProductSkuJpaEntity persistedSku = skuListCaptor.getValue().getFirst();
    assertThat(persistedSku.getProductId()).isEqualTo(productId);
    assertThat(persistedSku.getAttributes())
        .containsEntry("cor", "bege")
        .containsEntry("tamanho", "41");
    assertThat(persistedSku.getPrice()).isEqualByComparingTo("499.90");
    assertThat(persistedSku.getStock()).isEqualTo(8);
    assertThat(persistedSku.getSkuCode()).isEqualTo("TEN-COR-4-COR-BEG-TAM-41");
    assertThat(persistedSku.getActive()).isTrue();
    assertThat(persistedSku.getCreatedBy()).isEqualTo(userId);
    assertThat(result.getUuid()).isEqualTo(productId);
  }

  @Test
  void givenNoCurrentUser_whenSave_thenRejectMissingAuditUserBeforePersisting() {
    ProductDbRequestDTO request =
        new ProductDbRequestDTO("Product", "Description", null, null, List.of(), true);

    org.assertj.core.api.Assertions.assertThatNullPointerException()
        .isThrownBy(() -> adapter.save(request));

    verify(repository, never()).save(any(ProductJpaEntity.class));
    verifyNoInteractions(productSkuRepository);
  }

  @Test
  void givenProductAndCurrentUser_whenUpdate_thenPreservePartialUpdateAndSetAuditUser() {
    UUID productId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    LocalDateTime createdAt = LocalDateTime.of(2026, 8, 20, 9, 30);
    ProductJpaEntity product = new ProductJpaEntity();
    product.setId(productId);
    product.setName("Original");
    product.setDescription("Original description");
    product.setCreatedAt(createdAt);
    product.setBrandId(UUID.randomUUID());
    product.setCategoryId(UUID.randomUUID());
    when(repository.findById(productId)).thenReturn(Optional.of(product));
    when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
    when(repository.save(product)).thenReturn(product);

    ProductResponseDTO result =
        adapter.update(productId, new ProductUpdateCommand("Updated", null, null, null));

    assertThat(product.getName()).isEqualTo("Updated");
    assertThat(product.getDescription()).isEqualTo("Original description");
    assertThat(product.getUpdatedBy()).isEqualTo(userId);
    assertThat(result.getUuid()).isEqualTo(productId);
    verify(repository).save(product);
  }

  @Test
  void givenProductMissingDuringUpdate_whenUpdate_thenThrowProductBusinessException() {
    UUID productId = UUID.randomUUID();
    when(repository.findById(productId)).thenReturn(Optional.empty());

    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> adapter.update(productId, new ProductUpdateCommand(null, null, null, null)))
        .isInstanceOf(ProductBusinessException.class)
        .hasMessage("Product not found");
  }

  @Test
  void givenActiveProduct_whenDelete_thenSoftDeleteWithoutRemovingRow() {
    UUID productId = UUID.randomUUID();
    ProductJpaEntity product = new ProductJpaEntity();
    product.setId(productId);
    product.setActive(true);
    when(repository.findByIdAndActive(productId, true)).thenReturn(Optional.of(product));

    adapter.delete(productId);

    assertThat(product.getActive()).isFalse();
    verify(repository).save(product);
  }

  @Test
  void givenSkuCodes_whenCheckingExistence_thenDelegateCollectionToRepositoryOnce() {
    Set<String> skuCodes = Set.of("TEN-COR-PRE", "TEN-COR-AZU");
    when(productSkuRepository.existsBySkuCodeIn(skuCodes)).thenReturn(true);

    boolean exists = adapter.skuCodesExist(skuCodes);

    assertThat(exists).isTrue();
    verify(productSkuRepository).existsBySkuCodeIn(skuCodes);
  }
}
