package com.example.forum.content.web;

import com.example.forum.content.domain.*;
import com.example.forum.content.service.ForumService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {
  private final ForumService service;

  public PostController(ForumService service) {
    this.service = service;
  }

  @GetMapping
  public ForumService.PageResult<ForumService.PostSummary> list(
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) int size) {
    return service.list(page, size);
  }

  @GetMapping("/{id}")
  public ForumService.PostDetail detail(@PathVariable UUID id) {
    return service.detail(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Post create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PostRequest r) {
    return service.createPost(
        UUID.fromString(jwt.getSubject()),
        jwt.getClaimAsString("username"),
        r.title(),
        r.content());
  }

  @PostMapping("/{id}/comments")
  @ResponseStatus(HttpStatus.CREATED)
  public Comment comment(
      @PathVariable UUID id,
      @AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody CommentRequest r) {
    return service.createComment(
        id, UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("username"), r.content());
  }

  public record PostRequest(
      @NotBlank @Size(max = 120) String title, @NotBlank @Size(max = 20000) String content) {}

  public record CommentRequest(@NotBlank @Size(max = 2000) String content) {}
}
