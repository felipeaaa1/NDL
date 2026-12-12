package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.customer.CustomerResponseDTO;
import java.util.List;

public interface CustomerPresenter {
  CustomerResponseDTO prepareSuccessView(CustomerResponseDTO Customer);

  CustomerResponseDTO prepareFailView(String error);

  List<CustomerResponseDTO> prepareListSuccessView(List<CustomerResponseDTO> list);
}
