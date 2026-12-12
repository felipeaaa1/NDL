package com.ndlcommerce.adapters.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ndlcommerce.adapters.in.web.CustomerController;
import com.ndlcommerce.adapters.in.web.presenter.CustomerResponseFormatter;
import com.ndlcommerce.application.dto.customer.CustomerDbRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerGatewayResponseDTO;
import com.ndlcommerce.application.dto.user.UserGatewayResponseDTO;
import com.ndlcommerce.application.port.out.CustomerRegisterDsGateway;
import com.ndlcommerce.application.port.out.UserLookupPort;
import com.ndlcommerce.application.service.CustomerRegisterInteractor;
import com.ndlcommerce.config.exception.GlobalExceptionHandler;
import com.ndlcommerce.domain.UserType;
import com.ndlcommerce.domain.factory.implementation.CommonCustomerFactoryImp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

class CustomerControllerHttpContractTest {

  private CustomerRegisterDsGateway gateway;
  private UserLookupPort userGateway;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    gateway = mock(CustomerRegisterDsGateway.class);
    userGateway = mock(UserLookupPort.class);
    var interactor =
        new CustomerRegisterInteractor(
            gateway, new CustomerResponseFormatter(), new CommonCustomerFactoryImp(), userGateway);
    mockMvc =
        MockMvcBuilders.standaloneSetup(new CustomerController(interactor))
            .setControllerAdvice(
                new GlobalExceptionHandler(mock(View.class), new DefaultErrorAttributes()))
            .build();
  }

  private CustomerGatewayResponseDTO customer(UUID id, UUID userId) {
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

  @Test
  void givenValidBody_whenCreate_thenReturn200WithFormattedDate() throws Exception {
    UUID userId = UUID.randomUUID();
    UUID customerId = UUID.randomUUID();
    when(userGateway.getById(userId))
        .thenReturn(
            Optional.of(
                new UserGatewayResponseDTO(userId, "john", UserType.COMMON, "j@x.com", true)));
    when(gateway.save(any())).thenReturn(customer(customerId, userId));

    mockMvc
        .perform(
            post("/customer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"userID\":\""
                        + userId
                        + "\",\"name\":\"John Doe\",\"contact\":\"1199999\",\"address\":\"Street 1\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uuid").value(customerId.toString()))
        .andExpect(jsonPath("$.userLogin").value("john"))
        .andExpect(jsonPath("$.creationTime").value("12/08/2026 10:00"));
    verify(gateway).save(new CustomerDbRequestDTO("John Doe", "1199999", "Street 1", true, userId));
  }

  @Test
  void givenShortName_whenCreate_thenReturn422WithoutCallingGateway() throws Exception {
    mockMvc
        .perform(
            post("/customer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"userID\":\""
                        + UUID.randomUUID()
                        + "\",\"name\":\"Jo\",\"contact\":\"1199999\",\"address\":\"Street 1\"}"))
        .andExpect(status().isUnprocessableEntity());
    org.mockito.Mockito.verifyNoInteractions(gateway);
  }

  @Test
  void givenUnknownId_whenGetById_thenReturn404() throws Exception {
    UUID id = UUID.randomUUID();
    when(gateway.findById(id)).thenReturn(Optional.empty());

    mockMvc.perform(get("/customer/" + id)).andExpect(status().isNotFound());
  }
}
