package com.example.forum.content.service;

import com.example.forum.content.domain.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ForumService {
  private final PostMapper posts;
  private final CommentMapper comments;

  public ForumService(PostMapper posts, CommentMapper comments) {
    this.posts = posts;
    this.comments = comments;
  }

  @Transactional
  public Post createPost(UUID authorId, String authorName, String title, String content) {
    Post post = new Post(authorId, authorName, title.trim(), content.trim());
    posts.insert(post);
    return post;
  }

  @Transactional
  public Comment createComment(UUID postId, UUID authorId, String authorName, String content) {
    if (!posts.existsById(postId)) throw new NoSuchElementException("帖子不存在");
    Comment comment = new Comment(postId, authorId, authorName, content.trim());
    comments.insert(comment);
    return comment;
  }

  @Transactional(readOnly = true)
  public PageResult<PostSummary> list(int page, int size) {
    int safeSize = Math.min(Math.max(size, 1), 50);
    int safePage = Math.max(page, 0);
    List<PostSummary> items =
        posts.findPage((long) safePage * safeSize, safeSize).stream()
            .map(p -> new PostSummary(p, comments.countByPostId(p.getId())))
            .toList();
    return new PageResult<>(items, safePage, safeSize, posts.count());
  }

  @Transactional(readOnly = true)
  public PostDetail detail(UUID id) {
    Post p = posts.findById(id).orElseThrow(() -> new NoSuchElementException("帖子不存在"));
    return new PostDetail(p, comments.findByPostId(id));
  }

  public record PageResult<T>(List<T> content, int page, int size, long totalElements) {}

  public record PostSummary(Post post, long commentCount) {}

  public record PostDetail(Post post, List<Comment> comments) {}
}
