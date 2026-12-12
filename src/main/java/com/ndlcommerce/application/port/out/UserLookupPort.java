package com.ndlcommerce.application.port.out;

import com.ndlcommerce.application.dto.user.UserGatewayResponseDTO;
import java.util.Optional;
import java.util.UUID;

/** Read-only lookup of users needed by other aggregates (e.g. Customer references a user by id). */
public interface UserLookupPort {

  Optional<UserGatewayResponseDTO> getById(UUID userId);
}
