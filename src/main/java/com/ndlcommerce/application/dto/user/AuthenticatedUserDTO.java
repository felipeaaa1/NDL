package com.ndlcommerce.application.dto.user;

import com.ndlcommerce.domain.UserType;
import java.util.UUID;

public record AuthenticatedUserDTO(
    UUID id,
    String login,
    String passwordHash,
    UserType type,
    boolean enabled,
    boolean accountNonLocked,
    boolean accountNonExpired,
    boolean credentialsNonExpired,
    boolean emailValidated) {

  @Override
  public String toString() {
    return "AuthenticatedUserDTO[id=" + id + ", login=" + login + ", type=" + type + "]";
  }
}
