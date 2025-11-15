package com.facebook.newsfeed.domain.entity;

import java.time.Instant;
import java.util.Objects;

public class Post {
    private final Long id;
    private final Long userId;
    private final String content;
    private final String mediaUrl;
    private final Instant createdAt;
    private final Instant updatedAt;
    private long likeCount;
    private long commentCount;

    public Post(Long id, Long userId, String content, String mediaUrl,
                Instant createdAt, Instant updatedAt, long likeCount, long commentCount) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.mediaUrl = mediaUrl;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : Instant.now();
        this.likeCount = likeCount;
        this.commentCount = commentCount;
    }

    public void incrementLikeCount() {
        this.likeCount++;
    }

    public void decrementLikeCount() {
        if (this.likeCount > 0) {
            this.likeCount--;
        }
    }

    public void incrementCommentCount() {
        this.commentCount++;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public long getCommentCount() {
        return commentCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Post post = (Post) o;
        return Objects.equals(id, post.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
