package com.example.forum.user.service;

import com.example.forum.user.domain.*;
import com.example.forum.user.security.JwtService;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserMapper users;
  private final PasswordEncoder passwords;
  private final JwtService jwt;

  public AuthService(UserMapper users, PasswordEncoder passwords, JwtService jwt) {
    this.users = users;
    this.passwords = passwords;
    this.jwt = jwt;
  }

  @Transactional
  public AuthResult register(String username, String email, String password) {
    String name = username.trim().toLowerCase();
    String mail = email.trim().toLowerCase();
    if (users.existsByUsernameOrEmail(name, mail)) throw new IllegalArgumentException("用户名或邮箱已存在");
    User u = new User(name, mail, passwords.encode(password));
    users.insert(u);
    return result(u);
  }

  @Transactional(readOnly = true)
  public AuthResult login(String username, String password) {
    User u =
        users
            .findByUsername(username.trim().toLowerCase())
            .orElseThrow(() -> new BadCredentialsException("用户名或密码错误"));
    if (!passwords.matches(password, u.getPasswordHash()))
      throw new BadCredentialsException("用户名或密码错误");
    return result(u);
  }

  private AuthResult result(User u) {
    return new AuthResult(
        jwt.issue(u.getId(), u.getUsername()),
        new UserView(u.getId(), u.getUsername(), u.getEmail()));
  }

  public record AuthResult(String accessToken, UserView user) {}

  public record UserView(UUID id, String username, String email) {}
}
