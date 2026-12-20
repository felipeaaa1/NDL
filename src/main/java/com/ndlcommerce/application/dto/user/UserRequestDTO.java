package com.ndlcommerce.application.dto.user;

import com.ndlcommerce.domain.UserType;

public class UserRequestDTO {

  String login;

  String password;

  String email;

  UserType type;

  public UserRequestDTO(String login, UserType type, String email, String password) {
    this.login = login;
    this.type = type;
    this.email = email;
    this.password = password;
  }

  public String getEmail() {
    return email;
  }

  public UserType getType() {
    return type;
  }

  public String getLogin() {
    return login;
  }

  public String getPassword() {
    return password;
  }
}
