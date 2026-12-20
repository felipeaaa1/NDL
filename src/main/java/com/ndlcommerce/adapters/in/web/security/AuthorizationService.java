package com.ndlcommerce.adapters.in.web.security;

import com.ndlcommerce.application.port.in.UserAuthenticationInputBoundary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService implements UserDetailsService {

  private final UserAuthenticationInputBoundary userAuthentication;

  public AuthorizationService(UserAuthenticationInputBoundary userAuthentication) {
    this.userAuthentication = userAuthentication;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    // null keeps the previous contract: DaoAuthenticationProvider maps it to "user not found"
    return userAuthentication.findActiveByLogin(username).map(AuthenticatedUser::new).orElse(null);
  }
}
