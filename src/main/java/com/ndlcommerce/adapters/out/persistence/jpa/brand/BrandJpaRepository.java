package com.ndlcommerce.adapters.out.persistence.jpa.brand;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandJpaRepository extends JpaRepository<BrandJpaEntity, UUID> {
  Optional<BrandJpaEntity> findByIdAndActiveTrue(UUID uuid);

  boolean existsByNameAndActiveTrue(String name);

  boolean existsByNameAndIdNotAndActiveTrue(String name, UUID uuid);
}
