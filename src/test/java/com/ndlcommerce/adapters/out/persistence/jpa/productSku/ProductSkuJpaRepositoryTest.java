package com.ndlcommerce.adapters.out.persistence.jpa.productSku;

import static org.assertj.core.api.Assertions.assertThat;

import com.ndlcommerce.adapters.out.persistence.jpa.product.ProductJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.product.ProductJpaRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductSkuJpaRepositoryTest {

  @Autowired private ProductJpaRepository productRepository;
  @Autowired private ProductSkuJpaRepository skuRepository;
  @Autowired private EntityManager entityManager;

  private ProductJpaEntity product;
  private UUID brandId;
  private UUID categoryId;

  @BeforeEach
  void setup() {
    brandId = UUID.randomUUID();
    categoryId = UUID.randomUUID();
    product =
        productRepository.saveAndFlush(
            new ProductJpaEntity(
                "Cursor Shoe " + UUID.randomUUID(),
                "Cursor test",
                brandId,
                categoryId,
                UUID.randomUUID()));
  }

  @Test
  void givenSameCreatedAt_whenReadKeysetPages_thenOrderByIdAndAvoidOverlap() {
    LocalDateTime createdAt = LocalDateTime.of(2026, 9, 10, 10, 0);
    saveSkus(createdAt, 3);
    Sort sort = Sort.by(Sort.Order.asc("createdAt"), Sort.Order.desc("id"));

    Slice<ProductSkuJpaRepository.PublicProductSkuView> first =
        skuRepository.findPublicSkus(
            "", "", true, null, null, null, null, PageRequest.of(0, 2, sort));
    var cursor = first.getContent().getLast();
    Slice<ProductSkuJpaRepository.PublicProductSkuView> second =
        skuRepository.findPublicSkus(
            "",
            "",
            false,
            cursor.getCreatedAt(),
            cursor.getSkuId(),
            null,
            null,
            PageRequest.ofSize(2).withSort(sort));

    assertThat(first.getContent()).hasSize(2);
    assertThat(first.hasNext()).isTrue();
    assertThat(second.getContent()).hasSize(1);
    assertThat(second.hasNext()).isFalse();
    assertThat(first.getContent())
        .extracting(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
        .doesNotContain(second.getContent().getFirst().getSkuId());
    assertThat(first.getContent())
        .extracting(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
        .containsExactly(skuId(3), skuId(2));
  }

  @Test
  void givenNewSkuAfterFirstPage_whenReadNextPage_thenDoNotRepeatSeenItems() {
    LocalDateTime createdAt = LocalDateTime.of(2026, 9, 11, 10, 0);
    saveSkus(createdAt, 3);
    Sort sort = Sort.by(Sort.Order.asc("createdAt"), Sort.Order.desc("id"));
    Slice<ProductSkuJpaRepository.PublicProductSkuView> first =
        skuRepository.findPublicSkus(
            "", "", true, null, null, null, null, PageRequest.of(0, 2, sort));
    var cursor = first.getContent().getLast();
    ProductSkuJpaEntity inserted = saveSku(createdAt, 4);

    Slice<ProductSkuJpaRepository.PublicProductSkuView> second =
        skuRepository.findPublicSkus(
            "",
            "",
            false,
            cursor.getCreatedAt(),
            cursor.getSkuId(),
            null,
            null,
            PageRequest.ofSize(2).withSort(sort));

    var seen =
        new HashSet<>(
            first.getContent().stream()
                .map(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
                .toList());
    assertThat(second.getContent())
        .extracting(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
        .noneMatch(seen::contains);
    assertThat(second.getContent())
        .extracting(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
        .doesNotContain(inserted.getId());
  }

  @Test
  void givenExactlyPageSize_whenReadPage_thenKeepAllItemsAndNoNextCursor() {
    saveSkus(LocalDateTime.of(2026, 9, 12, 10, 0), 2);
    Sort sort = Sort.by(Sort.Order.asc("createdAt"), Sort.Order.desc("id"));

    Slice<ProductSkuJpaRepository.PublicProductSkuView> page =
        skuRepository.findPublicSkus(
            "", "", true, null, null, null, null, PageRequest.of(0, 2, sort));

    assertThat(page.getContent()).hasSize(2);
    assertThat(page.hasNext()).isFalse();
  }

  @Test
  void givenTextAndBrandCategoryFilters_whenFindPublicSkus_thenExcludeInactiveAndNonMatchingRows() {
    ProductSkuJpaEntity matchingSku = saveSkuFor(product.getId(), true);

    ProductJpaEntity otherBrand =
        saveProduct("Cursor Shoe other brand", "Cursor test", UUID.randomUUID(), categoryId, true);
    saveSkuFor(otherBrand.getId(), true);

    ProductJpaEntity otherCategory =
        saveProduct("Cursor Shoe other category", "Cursor test", brandId, UUID.randomUUID(), true);
    saveSkuFor(otherCategory.getId(), true);

    ProductJpaEntity inactiveProduct =
        saveProduct("Cursor Shoe inactive", "Cursor test", brandId, categoryId, false);
    saveSkuFor(inactiveProduct.getId(), true);
    saveSkuFor(product.getId(), false);

    Slice<ProductSkuJpaRepository.PublicProductSkuView> result =
        skuRepository.findPublicSkus(
            "cursor shoe",
            "cursor test",
            true,
            null,
            null,
            brandId,
            categoryId,
            PageRequest.ofSize(10)
                .withSort(Sort.by(Sort.Order.asc("createdAt"), Sort.Order.desc("id"))));

    assertThat(result.getContent())
        .extracting(ProductSkuJpaRepository.PublicProductSkuView::getSkuId)
        .containsExactly(matchingSku.getId());
  }

  private List<ProductSkuJpaEntity> saveSkus(LocalDateTime createdAt, int count) {
    return java.util.stream.IntStream.rangeClosed(1, count)
        .mapToObj(index -> saveSku(createdAt, index))
        .toList();
  }

  private ProductSkuJpaEntity saveSku(LocalDateTime createdAt, int index) {
    var sku =
        new ProductSkuJpaEntity(
            product.getId(),
            java.util.Map.of(),
            BigDecimal.valueOf(10 + index),
            5,
            "cursor-" + UUID.randomUUID(),
            true,
            UUID.randomUUID());
    var saved = skuRepository.saveAndFlush(sku);
    entityManager
        .createNativeQuery(
            "UPDATE ecommerce.product_sku SET id = :targetId, created_at = :createdAt WHERE id = :currentId")
        .setParameter("targetId", skuId(index))
        .setParameter("createdAt", createdAt)
        .setParameter("currentId", saved.getId())
        .executeUpdate();
    entityManager.clear();
    saved.setId(skuId(index));
    saved.setCreatedAt(createdAt);
    return saved;
  }

  private ProductJpaEntity saveProduct(
      String name, String description, UUID brand, UUID category, boolean active) {
    ProductJpaEntity entity =
        new ProductJpaEntity(name, description, brand, category, UUID.randomUUID());
    entity.setActive(active);
    return productRepository.saveAndFlush(entity);
  }

  private ProductSkuJpaEntity saveSkuFor(UUID productId, boolean active) {
    return skuRepository.saveAndFlush(
        new ProductSkuJpaEntity(
            productId,
            java.util.Map.of(),
            BigDecimal.TEN,
            3,
            "filter-" + UUID.randomUUID(),
            active,
            UUID.randomUUID()));
  }

  private UUID skuId(int index) {
    return UUID.fromString(String.format("00000000-0000-0000-0000-%012d", index));
  }
}
