package com.example.forum.user.web;

import com.example.forum.user.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService service;

  public AuthController(AuthService service) {
    this.service = service;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public AuthService.AuthResult register(@Valid @RequestBody RegisterRequest r) {
    return service.register(r.username(), r.email(), r.password());
  }

  @PostMapping("/login")
  public AuthService.AuthResult login(@Valid @RequestBody LoginRequest r) {
    return service.login(r.username(), r.password());
  }

  public record RegisterRequest(
      @NotBlank @Size(min = 3, max = 32) String username,
      @NotBlank @Email String email,
      @NotBlank @Size(min = 8, max = 72) String password) {}

  public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
}
