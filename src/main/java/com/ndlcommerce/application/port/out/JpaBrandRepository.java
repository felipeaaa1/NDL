package com.ndlcommerce.application.port.out;

import com.ndlcommerce.adapters.persistence.brand.BrandJpaEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaBrandRepository extends JpaRepository<BrandJpaEntity, UUID> {
  Optional<BrandJpaEntity> findByIdAndActiveTrue(UUID uuid);

  boolean existsByNameAndActiveTrue(String name);

  boolean existsByNameAndIdNotAndActiveTrue(String name, UUID uuid);
}
