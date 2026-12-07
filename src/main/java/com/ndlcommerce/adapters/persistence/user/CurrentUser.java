package com.ndlcommerce.adapters.persistence.user;

import com.ndlcommerce.application.port.out.CurrentUserProvider;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser implements CurrentUserProvider {

  private final JpaUserRepository userRepository;

  public CurrentUser(JpaUserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UUID getCurrentUserId() {

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null) {
      UserDataMapper user =
          (UserDataMapper) userRepository.findByLoginAndEnabledIsTrue(authentication.getName());
      return user != null ? user.getId() : null;
    }
    return null;
  }
}
