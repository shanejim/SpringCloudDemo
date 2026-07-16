CREATE DATABASE IF NOT EXISTS forum_content
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE forum_content;

CREATE TABLE IF NOT EXISTS post (
    id CHAR(36) PRIMARY KEY,
    author_id CHAR(36) NOT NULL,
    author_name VARCHAR(32) NOT NULL,
    title VARCHAR(120) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    INDEX idx_post_created_at (created_at DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS comment (
    id CHAR(36) PRIMARY KEY,
    post_id CHAR(36) NOT NULL,
    author_id CHAR(36) NOT NULL,
    author_name VARCHAR(32) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    INDEX idx_comment_post_created (post_id, created_at),
    CONSTRAINT fk_comment_post
        FOREIGN KEY (post_id) REFERENCES post (id)
        ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
