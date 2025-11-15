package com.facebook.newsfeed.domain.entity;

import java.time.Instant;
import java.util.Objects;

public record Like(
    Long id,
    Long postId,
    Long userId,
    Instant createdAt
) {
    public Like {
        Objects.requireNonNull(postId, "Post ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
