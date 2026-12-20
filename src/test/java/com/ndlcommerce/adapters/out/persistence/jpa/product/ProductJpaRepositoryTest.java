package com.ndlcommerce.adapters.out.persistence.jpa.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductJpaRepositoryTest {

  @Autowired private ProductJpaRepository repository;

  private UUID brandId;
  private UUID categoryId;

  @BeforeEach
  void setup() {
    brandId = UUID.randomUUID();
    categoryId = UUID.randomUUID();
    repository.saveAllAndFlush(
        List.of(
            product("Alpha Shoe", "Indoor shoe", true),
            product("Beta Shoe", "Indoor shoe", true),
            product("Gamma Shoe", "Outdoor shoe", true),
            product("Delta Shoe", "Indoor shoe", true),
            product("Inactive Shoe", "Indoor shoe", false)));
  }

  @Test
  void givenStableData_whenReadConsecutiveSlices_thenKeepOrderWithoutDuplicates() {
    Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    Pageable firstPage = PageRequest.of(0, 2, sort);
    Pageable secondPage = PageRequest.of(1, 2, sort);

    Slice<ProductJpaEntity> first = repository.findProducts("", "", null, null, firstPage);
    Slice<ProductJpaEntity> second = repository.findProducts("", "", null, null, secondPage);
    Slice<ProductJpaEntity> repeatedFirst = repository.findProducts("", "", null, null, firstPage);

    List<ProductJpaEntity> products =
        List.of(first.getContent(), second.getContent()).stream().flatMap(List::stream).toList();
    assertThat(first.hasNext()).isTrue();
    assertThat(second.hasNext()).isFalse();
    assertThat(products).hasSize(4);
    assertThat(products)
        .extracting(ProductJpaEntity::getCreatedAt)
        .isSortedAccordingTo(java.util.Comparator.reverseOrder());
    assertThat(products).extracting(ProductJpaEntity::getId).doesNotHaveDuplicates();
    assertThat(repeatedFirst.getContent())
        .extracting(ProductJpaEntity::getId)
        .containsExactlyElementsOf(
            first.getContent().stream().map(ProductJpaEntity::getId).toList());
  }

  @Test
  void givenFilters_whenFindProducts_thenReturnOnlyMatchingActiveProducts() {
    Pageable pageable =
        PageRequest.of(0, 15, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));

    Slice<ProductJpaEntity> result =
        repository.findProducts("shoe", "indoor", brandId, categoryId, pageable);

    assertThat(result.getContent())
        .extracting(ProductJpaEntity::getName)
        .containsExactlyInAnyOrder("Alpha Shoe", "Beta Shoe", "Delta Shoe");
    assertThat(result.getContent()).allMatch(ProductJpaEntity::getActive);
  }

  private ProductJpaEntity product(String name, String description, boolean active) {
    ProductJpaEntity product =
        new ProductJpaEntity(name, description, brandId, categoryId, UUID.randomUUID());
    product.setActive(active);
    return product;
  }
}
