package com.ndlcommerce.application.dto.customer;

import java.util.UUID;

public class CustomerRequestDTO {

  private final UUID userID;
  private final String name;
  private final String contact;
  private final String address;

  public CustomerRequestDTO(UUID userID, String name, String contact, String address) {
    this.userID = userID;
    this.name = name;
    this.contact = contact;
    this.address = address;
  }

  public UUID getUserID() {
    return userID;
  }

  public String getName() {
    return name;
  }

  public String getContact() {
    return contact;
  }

  public String getAddress() {
    return address;
  }
}
