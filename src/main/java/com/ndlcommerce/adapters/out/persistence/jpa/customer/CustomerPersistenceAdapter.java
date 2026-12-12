package com.ndlcommerce.adapters.out.persistence.jpa.customer;

import com.ndlcommerce.adapters.persistence.user.JpaUserRepository;
import com.ndlcommerce.adapters.persistence.user.UserDataMapper;
import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.application.port.out.CustomerRegisterDsGateway;
import com.ndlcommerce.config.exception.BusinessException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CustomerPersistenceAdapter implements CustomerRegisterDsGateway {

  private final JpaCustomerRepository repository;
  private final JpaUserRepository userRepository;
  private final CurrentUserProvider currentUserProvider;

  public CustomerPersistenceAdapter(
      JpaCustomerRepository repository,
      JpaUserRepository userRepository,
      CurrentUserProvider currentUserProvider) {
    this.repository = repository;
    this.userRepository = userRepository;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean existsByName(String name) {
    return repository.existsByName(name);
  }

  @Override
  public List<CustomerGatewayResponseDTO> list(
      CustomerDbRequestDTO requestDTO, Integer page, Integer size) {

    return repository
        .search(
            requestDTO.getUserLogin(),
            requestDTO.getName(),
            requestDTO.getContact(),
            requestDTO.isActive(),
            page,
            size)
        .stream()
        .map(this::toGatewayResponse)
        .toList();
  }

  @Override
  public CustomerGatewayResponseDTO save(CustomerDbRequestDTO requestDTO) {
    UserDataMapper user =
        userRepository
            .findById(requestDTO.getUserId())
            .orElseThrow(
                () ->
                    new BusinessException(
                        "não era para essa excessão ter chegado aqui. coloca no interactor."));

    CustomerJpaEntity entity =
        new CustomerJpaEntity(
            user,
            requestDTO.getName(),
            requestDTO.getContact(),
            requestDTO.getAddress(),
            currentUserProvider.getCurrentUserId());

    return toGatewayResponse(repository.save(entity));
  }

  @Override
  public Optional<CustomerGatewayResponseDTO> findById(UUID uuid) {
    return repository.findById(uuid).map(this::toGatewayResponse);
  }

  @Override
  public boolean existsByNameAndNotID(UUID id, String name) {
    return repository.existsByNameAndIdNot(name, id);
  }

  @Override
  public CustomerGatewayResponseDTO update(UUID uuid, CustomerDbRequestDTO dbRequestDTO) {
    Optional<CustomerJpaEntity> customerOptional = repository.findById(uuid);

    if (customerOptional.isEmpty()) {
      return null;
    }
    UserDataMapper user =
        dbRequestDTO.getUserId() != null
            ? userRepository
                .findById(dbRequestDTO.getUserId())
                .orElseThrow(
                    () ->
                        new BusinessException(
                            "não era para essa excessão ter chegado aqui. coloca no interactor."))
            : null;

    CustomerJpaEntity customerToUpdate = customerOptional.get();

    customerToUpdate.setName(
        dbRequestDTO.getName() == null ? customerToUpdate.getName() : dbRequestDTO.getName());
    customerToUpdate.setAddress(
        dbRequestDTO.getAddress() == null
            ? customerToUpdate.getAddress()
            : dbRequestDTO.getAddress());
    customerToUpdate.setContact(
        dbRequestDTO.getContact() == null
            ? customerToUpdate.getContact()
            : dbRequestDTO.getContact());
    customerToUpdate.setActive(dbRequestDTO.isActive());
    customerToUpdate.setUpdatedBy(currentUserProvider.getCurrentUserId());
    customerToUpdate.setUser(user == null ? customerToUpdate.getUser() : user);

    return toGatewayResponse(repository.save(customerToUpdate));
  }

  @SuppressWarnings("OptionalGetWithoutIsPresent")
  @Override
  public void delete(UUID id) {
    Optional<CustomerJpaEntity> toBeDeleted = repository.findById(id);
    repository.delete(toBeDeleted.get());
  }

  private CustomerGatewayResponseDTO toGatewayResponse(CustomerJpaEntity entity) {
    return new CustomerGatewayResponseDTO(
        entity.getId(),
        entity.getUser().getId(),
        entity.getUser().getLogin(),
        entity.getName(),
        entity.getContact(),
        entity.getAddress(),
        entity.isActive(),
        entity.getCreatedAt());
  }
}
