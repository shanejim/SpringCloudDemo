package com.example.forum.content.domain;

import java.time.Instant;
import java.util.*;

public class Post {
  private UUID id;
  private UUID authorId;
  private String authorName;
  private String title;
  private String content;
  private Instant createdAt;
  private Instant updatedAt;
  private long version;

  public Post() {}

  public Post(UUID authorId, String authorName, String title, String content) {
    this.id = UUID.randomUUID();
    this.authorId = authorId;
    this.authorName = authorName;
    this.title = title;
    this.content = content;
    this.createdAt = Instant.now();
    this.updatedAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public UUID getAuthorId() {
    return authorId;
  }

  public String getAuthorName() {
    return authorName;
  }

  public String getTitle() {
    return title;
  }

  public String getContent() {
    return content;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public long getVersion() {
    return version;
  }
}
