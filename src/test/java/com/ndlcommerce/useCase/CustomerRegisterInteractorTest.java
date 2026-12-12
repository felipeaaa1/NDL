package com.ndlcommerce.useCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import com.ndlcommerce.application.dto.customer.CustomerRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerResponseDTO;
import com.ndlcommerce.application.dto.user.UserGatewayResponseDTO;
import com.ndlcommerce.application.port.out.CustomerPresenter;
import com.ndlcommerce.application.port.out.CustomerRegisterDsGateway;
import com.ndlcommerce.application.port.out.UserLookupPort;
import com.ndlcommerce.application.service.CustomerRegisterInteractor;
import com.ndlcommerce.domain.UserType;
import com.ndlcommerce.domain.factory.implementation.CommonCustomerFactoryImp;
import com.ndlcommerce.domain.factory.interfaces.CustomerFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CustomerRegisterInteractorTest {

  private CustomerRegisterDsGateway customerRegisterDsGateway;
  private CustomerPresenter customerPresenter;
  private CustomerFactory customerFactory;
  private UserLookupPort userDsGateway;
  private CustomerRegisterInteractor interactor;

  @BeforeEach
  void setUp() {
    customerRegisterDsGateway = mock(CustomerRegisterDsGateway.class);
    customerPresenter = mock(CustomerPresenter.class);
    customerFactory = mock(CustomerFactory.class);
    userDsGateway = mock(UserLookupPort.class);
    interactor =
        new CustomerRegisterInteractor(
            customerRegisterDsGateway, customerPresenter, customerFactory, userDsGateway);
  }

  private CustomerGatewayResponseDTO gatewayCustomer(UUID id, UUID userId) {
    return new CustomerGatewayResponseDTO(
        id,
        userId,
        "john",
        "John Doe",
        "1199999",
        "Street 1",
        true,
        LocalDateTime.parse("2026-08-12T10:00:00"));
  }

  private UserGatewayResponseDTO user(UUID userId, boolean enabled) {
    return new UserGatewayResponseDTO(userId, "john", UserType.COMMON, "j@x.com", enabled);
  }

  @Test
  void givenInactiveUser_whenCreate_thenFailWithoutSaving() {
    UUID userId = UUID.randomUUID();
    when(userDsGateway.getById(userId)).thenReturn(Optional.of(user(userId, false)));

    interactor.create(new CustomerRequestDTO(userId, "John Doe", "1199999", "Street 1"));

    verify(customerPresenter).prepareFailView("UserNotExistsOrInactive");
    verify(customerRegisterDsGateway, never()).save(any());
  }

  @Test
  void givenValidRequest_whenCreate_thenSaveAndPresentGatewayResponse() {
    UUID userId = UUID.randomUUID();
    UUID customerId = UUID.randomUUID();
    interactor =
        new CustomerRegisterInteractor(
            customerRegisterDsGateway,
            customerPresenter,
            new CommonCustomerFactoryImp(),
            userDsGateway);
    when(userDsGateway.getById(userId)).thenReturn(Optional.of(user(userId, true)));
    when(customerRegisterDsGateway.existsByName("John Doe")).thenReturn(false);
    when(customerRegisterDsGateway.save(any())).thenReturn(gatewayCustomer(customerId, userId));
    when(customerPresenter.prepareSuccessView(any())).thenAnswer(inv -> inv.getArgument(0));

    CustomerResponseDTO response =
        interactor.create(new CustomerRequestDTO(userId, "John Doe", "1199999", "Street 1"));

    assertThat(response.getUuid()).isEqualTo(customerId);
    assertThat(response.getUserLogin()).isEqualTo("john");
    assertThat(response.getCreationTime()).isEqualTo("2026-08-12T10:00");
    verify(customerRegisterDsGateway)
        .save(new CustomerDbRequestDTO("John Doe", "1199999", "Street 1", true, userId));
  }

  @Test
  void givenExistingName_whenCreate_thenFailWithExistsByName() {
    UUID userId = UUID.randomUUID();
    when(userDsGateway.getById(userId)).thenReturn(Optional.of(user(userId, true)));
    when(customerRegisterDsGateway.existsByName("John Doe")).thenReturn(true);

    interactor.create(new CustomerRequestDTO(userId, "John Doe", "1199999", "Street 1"));

    verify(customerPresenter).prepareFailView("existsByName");
    verify(customerRegisterDsGateway, never()).save(any());
  }

  @Test
  void givenUnknownId_whenGetById_thenFailWithNotFound() {
    UUID id = UUID.randomUUID();
    when(customerRegisterDsGateway.findById(id)).thenReturn(Optional.empty());

    interactor.getById(id);

    verify(customerPresenter).prepareFailView("NotFound");
  }

  @Test
  void givenExistingCustomer_whenDelete_thenDeleteById() {
    UUID id = UUID.randomUUID();
    when(customerRegisterDsGateway.findById(id))
        .thenReturn(Optional.of(gatewayCustomer(id, UUID.randomUUID())));

    interactor.deleteCustomer(id);

    verify(customerRegisterDsGateway).delete(id);
    verify(customerPresenter).prepareSuccessView(null);
  }

  @Test
  void givenNullFilter_whenListCustomers_thenUseEmptyFilterAndReturnListSuccess() {
    ArgumentCaptor<CustomerDbRequestDTO> filterCaptor =
        ArgumentCaptor.forClass(CustomerDbRequestDTO.class);
    List<CustomerResponseDTO> emptyResponse = List.of();

    when(customerRegisterDsGateway.list(any(CustomerDbRequestDTO.class), eq(0), eq(10)))
        .thenReturn(List.of());
    when(customerPresenter.prepareListSuccessView(any())).thenReturn(emptyResponse);

    List<CustomerResponseDTO> response = interactor.list(null, 0, 10);

    assertThat(response).isSameAs(emptyResponse);
    verify(customerRegisterDsGateway).list(filterCaptor.capture(), eq(0), eq(10));
    CustomerDbRequestDTO capturedFilter = filterCaptor.getValue();
    assertThat(capturedFilter.getName()).isNull();
    assertThat(capturedFilter.getContact()).isNull();
    assertThat(capturedFilter.getAddress()).isNull();
    assertThat(capturedFilter.getUserLogin()).isNull();
    assertThat(capturedFilter.isActive()).isTrue();
    verify(customerPresenter).prepareListSuccessView(any());
  }
}
