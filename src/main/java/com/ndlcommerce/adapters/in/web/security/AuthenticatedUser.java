package com.ndlcommerce.adapters.in.web.security;

import com.ndlcommerce.application.dto.user.AuthenticatedUserDTO;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthenticatedUser implements UserDetails {

  private final AuthenticatedUserDTO user;

  public AuthenticatedUser(AuthenticatedUserDTO user) {
    this.user = user;
  }

  public boolean isEmailValidated() {
    return user.emailValidated();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + user.type().name()));
  }

  @Override
  public String getPassword() {
    return user.passwordHash();
  }

  @Override
  public String getUsername() {
    return user.login();
  }

  @Override
  public boolean isAccountNonExpired() {
    return user.accountNonExpired();
  }

  @Override
  public boolean isAccountNonLocked() {
    return user.accountNonLocked();
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return user.credentialsNonExpired();
  }

  @Override
  public boolean isEnabled() {
    return user.enabled();
  }
}
