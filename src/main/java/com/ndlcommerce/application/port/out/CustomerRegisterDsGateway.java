package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRegisterDsGateway {

  boolean existsByName(String name);

  List<CustomerGatewayResponseDTO> list(
      CustomerDbRequestDTO requestDTO, Integer page, Integer size);

  CustomerGatewayResponseDTO save(CustomerDbRequestDTO requestDTO);

  Optional<CustomerGatewayResponseDTO> findById(UUID uuid);

  boolean existsByNameAndNotID(UUID id, String name);

  CustomerGatewayResponseDTO update(UUID id, CustomerDbRequestDTO dbRequestDTO);

  void delete(UUID id);
}
