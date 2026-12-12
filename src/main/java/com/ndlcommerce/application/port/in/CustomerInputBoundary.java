package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.customer.CustomerFilterDTO;
import com.ndlcommerce.application.dto.customer.CustomerRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerResponseDTO;
import java.util.List;
import java.util.UUID;

public interface CustomerInputBoundary {
  CustomerResponseDTO create(CustomerRequestDTO requestModel);

  List<?> list(CustomerFilterDTO requestModel, int page, int size);

  CustomerResponseDTO getById(UUID userId);

  CustomerResponseDTO updateCustomer(UUID customerId, CustomerRequestDTO requestModel);

  CustomerResponseDTO deleteCustomer(UUID uuid);
}
