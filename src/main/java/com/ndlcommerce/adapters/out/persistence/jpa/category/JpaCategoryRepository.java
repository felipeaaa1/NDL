package com.ndlcommerce.adapters.out.persistence.jpa.category;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCategoryRepository extends JpaRepository<CategoryJpaEntity, UUID> {

  boolean existsByNameAndActiveTrue(String name);

  boolean existsByNameAndIdNotAndActiveTrue(String name, UUID uuid);

  boolean existsByIdAndActiveTrue(UUID parentId);

  Optional<CategoryJpaEntity> findByIdAndActiveTrue(UUID uuid);
}
