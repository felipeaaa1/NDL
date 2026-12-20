package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.user.AuthenticatedUserDTO;
import com.ndlcommerce.application.port.in.UserAuthenticationInputBoundary;
import com.ndlcommerce.application.port.out.UserCredentialsGateway;
import java.util.Optional;

public class UserAuthenticationService implements UserAuthenticationInputBoundary {

  private final UserCredentialsGateway credentialsGateway;

  public UserAuthenticationService(UserCredentialsGateway credentialsGateway) {
    this.credentialsGateway = credentialsGateway;
  }

  @Override
  public Optional<AuthenticatedUserDTO> findActiveByLogin(String login) {
    return credentialsGateway.findActiveByLogin(login);
  }
}
