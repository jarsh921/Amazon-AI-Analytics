package com.amazonaianalytics.auth;

import java.util.UUID;

@SuppressWarnings("AbbreviationAsWordInName")
public class UserDTO {

  private UUID id;

  private String emailAddress;

  private String password;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getEmailAddress() {
    return emailAddress;
  }

  public void setEmailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
