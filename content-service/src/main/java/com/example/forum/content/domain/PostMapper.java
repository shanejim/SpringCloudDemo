package com.example.forum.content.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostMapper {
  int insert(Post post);

  Optional<Post> findById(UUID id);

  boolean existsById(UUID id);

  List<Post> findPage(@Param("offset") long offset, @Param("limit") int limit);

  long count();
}
