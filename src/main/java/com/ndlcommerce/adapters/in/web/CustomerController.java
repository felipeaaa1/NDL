package com.ndlcommerce.adapters.in.web;

import com.ndlcommerce.adapters.in.web.dto.CustomerWebRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerFilterDTO;
import com.ndlcommerce.application.dto.customer.CustomerRequestDTO;
import com.ndlcommerce.application.dto.customer.CustomerResponseDTO;
import com.ndlcommerce.application.port.in.CustomerInputBoundary;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

@RestController
@EnableMethodSecurity
@RequestMapping("/customer")
@Tag(name = "Clientes")
public class CustomerController {

  private final CustomerInputBoundary customerInput;

  public CustomerController(CustomerInputBoundary customerInput) {
    this.customerInput = customerInput;
  }

  @PostMapping("/search")
  public ResponseEntity<?> listCustomers(
      @RequestBody(required = false) CustomerFilterDTO filter,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "103") int size) {
    CustomerFilterDTO customerFilter = filter != null ? filter : new CustomerFilterDTO();
    var result = customerInput.list(customerFilter, page, size);
    return ResponseEntity.ok().body(result);
  }

  @GetMapping("{id}")
  public ResponseEntity<?> getCustomerById(@PathVariable("id") String id) {
    var result = customerInput.getById(UUID.fromString(id));
    return ResponseEntity.ok().body(result);
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<?> create(@Valid @RequestBody CustomerWebRequestDTO requestModel) {
    var userCreated = customerInput.create(toApplicationRequest(requestModel));
    return ResponseEntity.ok().body(userCreated);
  }

  @PutMapping("{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> updateCustomer(
      @PathVariable("id") String id, @RequestBody CustomerWebRequestDTO requestModel) {

    var response =
        customerInput.updateCustomer(UUID.fromString(id), toApplicationRequest(requestModel));

    return ResponseEntity.ok().body(response);
  }

  @DeleteMapping("{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public ResponseEntity<?> deleteCustomer(@PathVariable("id") String id) {
    CustomerResponseDTO responseDTO = customerInput.deleteCustomer(UUID.fromString(id));
    return ResponseEntity.ok().body(responseDTO);
  }

  private CustomerRequestDTO toApplicationRequest(CustomerWebRequestDTO request) {
    return new CustomerRequestDTO(
        request.userID(), request.name(), request.contact(), request.address());
  }
}
