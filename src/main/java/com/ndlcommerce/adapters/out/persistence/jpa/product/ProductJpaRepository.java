package com.ndlcommerce.adapters.out.persistence.jpa.product;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, UUID> {

  boolean existsByNameAndActive(String name, boolean active);

  boolean existsByNameAndIdNotAndActive(String name, UUID uuid, boolean active);

  Optional<ProductJpaEntity> findByIdAndActive(UUID id, boolean active);

  @Query(
      """
      SELECT p
      FROM ProductDataMapper p
      WHERE p.active = true
        AND LOWER(p.name)
            LIKE LOWER(CONCAT('%', :name, '%'))
        AND LOWER(p.description)
            LIKE LOWER(CONCAT('%', :description, '%'))
        AND (:brandId IS NULL OR p.brandId = :brandId)
        AND (:categoryId IS NULL OR p.categoryId = :categoryId)
      """)
  Slice<ProductJpaEntity> findProducts(
      @Param("name") String name,
      @Param("description") String description,
      @Param("brandId") UUID brandId,
      @Param("categoryId") UUID categoryId,
      Pageable pageable);
}
