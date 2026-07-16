package com.example.forum.user.domain;

import java.time.Instant;
import java.util.UUID;

public class User {
  private UUID id;
  private String username;
  private String email;
  private String passwordHash;
  private Instant createdAt;

  public User() {}

  public User(String username, String email, String passwordHash) {
    this.id = UUID.randomUUID();
    this.username = username;
    this.email = email;
    this.passwordHash = passwordHash;
    this.createdAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
