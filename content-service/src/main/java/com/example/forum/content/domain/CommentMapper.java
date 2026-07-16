package com.example.forum.content.domain;

import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper {
  int insert(Comment comment);

  List<Comment> findByPostId(UUID postId);

  long countByPostId(UUID postId);
}
