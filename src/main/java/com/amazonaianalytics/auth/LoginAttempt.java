package com.amazonaianalytics.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.UUID;

@Entity
@Table(name = "login_attempts")
public class LoginAttempt implements Serializable {
  @Id
  @GeneratedValue(generator = "existing-or-new-uuid2")
  @Column(name = "id", nullable = false, unique = true)
  private UUID id;

  @Column(name = "email")
  @NotNull
  private String email;

  @Column(name = "success")
  @NotNull
  private boolean success;

  @Column(name = "created_at")
  @NotNull
  private LocalDateTime createdAt;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public boolean isSuccess() {
    return success;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
