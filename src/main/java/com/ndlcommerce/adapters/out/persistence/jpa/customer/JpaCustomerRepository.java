package com.ndlcommerce.adapters.out.persistence.jpa.customer;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCustomerRepository
    extends JpaRepository<CustomerJpaEntity, UUID>, CustomCustomerRepository {
  boolean existsByName(String name);

  boolean existsByNameAndIdNot(String name, UUID id);
}
