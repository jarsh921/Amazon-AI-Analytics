package com.amazonaianalytics.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Entity class for User. */
@Entity
@Table(name = "user",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email_address")
        })
public class User implements Serializable {
  @Id
  @GeneratedValue(generator = "existing-or-new-uuid2")
  @Column(name = "id", nullable = false, unique = true)
  private UUID id;

  @Column(name = "email_address")
  @NotNull
  @Email(message = "Invalid email format")
  private String emailAddress;

  @Column(name = "password")
  @NotNull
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

  public Set<Role> getRoles() {
    return new HashSet<>();
  }
}
