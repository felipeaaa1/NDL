package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerFilterDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import com.ndlcommerce.application.dto.customer.CustomerRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerResponseDTO;
import com.ndlcommerce.application.dto.user.UserGatewayResponseDTO;
import com.ndlcommerce.application.port.in.CustomerInputBoundary;
import com.ndlcommerce.application.port.out.CustomerPresenter;
import com.ndlcommerce.application.port.out.CustomerRegisterDsGateway;
import com.ndlcommerce.application.port.out.UserLookupPort;
import com.ndlcommerce.domain.factory.interfaces.CustomerFactory;
import com.ndlcommerce.domain.model.interfaces.Customer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CustomerRegisterInteractor implements CustomerInputBoundary {

  final CustomerRegisterDsGateway customerRegisterDsGateway;
  final CustomerPresenter customerPresenter;
  final CustomerFactory customerFactory;
  final UserLookupPort userDsGateway;

  public CustomerRegisterInteractor(
      CustomerRegisterDsGateway customerRegisterDsGateway,
      CustomerPresenter customerPresenter,
      CustomerFactory customerFactory,
      UserLookupPort userDsGateway) {
    this.customerRegisterDsGateway = customerRegisterDsGateway;
    this.customerPresenter = customerPresenter;
    this.customerFactory = customerFactory;
    this.userDsGateway = userDsGateway;
  }

  @Override
  public CustomerResponseDTO create(CustomerRequestDTO requestModel) {
    Optional<UserGatewayResponseDTO> userOptional = userDsGateway.getById(requestModel.getUserID());

    if (userOptional.isEmpty() || !userOptional.get().enabled()) {
      return customerPresenter.prepareFailView("UserNotExistsOrInactive");
    }
    if (customerRegisterDsGateway.existsByName(requestModel.getName())) {
      return customerPresenter.prepareFailView("existsByName");
    }

    Customer customer =
        customerFactory.create(
            requestModel.getUserID(),
            requestModel.getName(),
            requestModel.getContact(),
            requestModel.getAddress());

    if (!customer.nameIsValid()) {
      return customerPresenter.prepareFailView("NameNotValid");
    }

    CustomerDbRequestDTO dbRequestDTO =
        new CustomerDbRequestDTO(
            customer.getName(),
            customer.getContact(),
            customer.getAddress(),
            true,
            customer.getUserId());

    CustomerGatewayResponseDTO saved = customerRegisterDsGateway.save(dbRequestDTO);

    return customerPresenter.prepareSuccessView(toResponse(saved));
  }

  @Override
  public List<CustomerResponseDTO> list(CustomerFilterDTO filter, int page, int size) {

    // dto usado no gateway (similar ao UserDbRequestDTO)
    CustomerDbRequestDTO dbFilter =
        new CustomerDbRequestDTO(
            filter != null ? filter.getName() : null,
            filter != null ? filter.getContact() : null,
            filter != null ? filter.getAddress() : null,
            filter != null && filter.getActive() != null ? filter.getActive() : true,
            filter != null ? filter.getUserLogin() : null);

    List<CustomerGatewayResponseDTO> list = customerRegisterDsGateway.list(dbFilter, page, size);

    List<CustomerResponseDTO> responseList = list.stream().map(this::toResponse).toList();

    return customerPresenter.prepareListSuccessView(responseList);
  }

  @Override
  public CustomerResponseDTO getById(UUID customerId) {
    Optional<CustomerGatewayResponseDTO> optional = customerRegisterDsGateway.findById(customerId);
    if (optional.isEmpty()) {
      return customerPresenter.prepareFailView("NotFound");
    }

    return customerPresenter.prepareSuccessView(toResponse(optional.get()));
  }

  @Override
  public CustomerResponseDTO updateCustomer(UUID customerId, CustomerRequestDTO requestModel) {
    Optional<CustomerGatewayResponseDTO> existing = customerRegisterDsGateway.findById(customerId);
    if (existing.isEmpty()) {
      return customerPresenter.prepareFailView("NotFound");
    }

    if (customerRegisterDsGateway.existsByNameAndNotID(
        existing.get().id(), requestModel.getName())) {
      return customerPresenter.prepareFailView("existsByName");
    }

    Customer customer =
        customerFactory.create(
            requestModel.getUserID(),
            requestModel.getName(),
            requestModel.getContact(),
            requestModel.getAddress());

    if (requestModel.getName() != null && !customer.nameIsValid()) {
      return customerPresenter.prepareFailView("NameNotValid");
    }

    CustomerDbRequestDTO dbRequestDTO =
        new CustomerDbRequestDTO(
            customer.getName(),
            customer.getContact(),
            customer.getAddress(),
            true,
            customer.getUserId());

    CustomerGatewayResponseDTO updated =
        customerRegisterDsGateway.update(existing.get().id(), dbRequestDTO);

    return customerPresenter.prepareSuccessView(toResponse(updated));
  }

  @Override
  public CustomerResponseDTO deleteCustomer(UUID uuid) {
    Optional<CustomerGatewayResponseDTO> existing = customerRegisterDsGateway.findById(uuid);
    if (existing.isEmpty()) {
      return customerPresenter.prepareFailView("NotFound");
    }

    customerRegisterDsGateway.delete(existing.get().id());

    return customerPresenter.prepareSuccessView(null);
  }

  private CustomerResponseDTO toResponse(CustomerGatewayResponseDTO customer) {
    return new CustomerResponseDTO(
        customer.id(),
        customer.userLogin(),
        customer.name(),
        customer.contact(),
        customer.createdAt().toString());
  }
}
