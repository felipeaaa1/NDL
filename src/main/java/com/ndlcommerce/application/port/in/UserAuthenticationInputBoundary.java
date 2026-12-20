package com.ndlcommerce.application.port.in;

import com.ndlcommerce.application.dto.user.AuthenticatedUserDTO;
import java.util.Optional;

public interface UserAuthenticationInputBoundary {

  Optional<AuthenticatedUserDTO> findActiveByLogin(String login);
}
