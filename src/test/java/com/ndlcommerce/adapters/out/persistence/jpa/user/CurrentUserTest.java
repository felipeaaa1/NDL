package com.ndlcommerce.adapters.out.persistence.jpa.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class CurrentUserTest {

  private final UserJpaRepository userRepository = mock(UserJpaRepository.class);
  private final CurrentUser currentUser = new CurrentUser(userRepository);

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  private void authenticateAs(String login) {
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(login, null));
  }

  @Test
  void givenNoAuthentication_whenGetCurrentUserId_thenReturnNull() {
    assertThat(currentUser.getCurrentUserId()).isNull();
  }

  @Test
  void givenAuthenticatedUser_whenGetCurrentUserId_thenReturnUserId() {
    UUID id = UUID.randomUUID();
    UserJpaEntity user = new UserJpaEntity();
    user.setId(id);
    when(userRepository.findByLoginAndEnabledIsTrue("felipe")).thenReturn(user);
    authenticateAs("felipe");

    assertThat(currentUser.getCurrentUserId()).isEqualTo(id);
  }

  @Test
  void givenUserNotFound_whenGetCurrentUserId_thenReturnNullWithoutError() {
    when(userRepository.findByLoginAndEnabledIsTrue("anonymousUser")).thenReturn(null);
    authenticateAs("anonymousUser");

    assertThat(currentUser.getCurrentUserId()).isNull();
  }
}
