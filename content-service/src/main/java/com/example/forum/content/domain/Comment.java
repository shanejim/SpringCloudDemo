package com.example.forum.content.domain;

import java.time.Instant;
import java.util.*;

public class Comment {
  private UUID id;
  private UUID postId;
  private UUID authorId;
  private String authorName;
  private String content;
  private Instant createdAt;

  public Comment() {}

  public Comment(UUID postId, UUID authorId, String authorName, String content) {
    this.id = UUID.randomUUID();
    this.postId = postId;
    this.authorId = authorId;
    this.authorName = authorName;
    this.content = content;
    this.createdAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public UUID getPostId() {
    return postId;
  }

  public UUID getAuthorId() {
    return authorId;
  }

  public String getAuthorName() {
    return authorName;
  }

  public String getContent() {
    return content;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
