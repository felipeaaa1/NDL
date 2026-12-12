package com.ndlcommerce.adapters.out.persistence.jpa.customer;

import java.util.List;

public interface CustomCustomerRepository {
  List<CustomerJpaEntity> search(
      String login, String name, String contact, Boolean active, Integer page, Integer size);
}
