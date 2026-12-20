package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.user.AuthenticatedUserDTO;
import java.util.Optional;

public interface UserCredentialsGateway {

  Optional<AuthenticatedUserDTO> findActiveByLogin(String login);
}
