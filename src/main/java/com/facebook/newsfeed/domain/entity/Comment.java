package com.facebook.newsfeed.domain.entity;

import java.time.Instant;
import java.util.Objects;

public class Comment {
    private final Long id;
    private final Long postId;
    private final Long userId;
    private final String content;
    private final Instant createdAt;

    public Comment(Long id, Long postId, Long userId, String content, Instant createdAt) {
        this.id = id;
        this.postId = Objects.requireNonNull(postId, "Post ID cannot be null");
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getPostId() {
        return postId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Comment comment = (Comment) o;
        return Objects.equals(id, comment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
