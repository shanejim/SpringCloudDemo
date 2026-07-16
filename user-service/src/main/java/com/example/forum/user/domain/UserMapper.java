package com.example.forum.user.domain;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
  Optional<User> findByUsername(String username);

  boolean existsByUsernameOrEmail(@Param("username") String username, @Param("email") String email);

  int insert(User user);
}
