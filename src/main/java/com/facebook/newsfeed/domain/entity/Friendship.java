package com.facebook.newsfeed.domain.entity;

import java.time.Instant;
import java.util.Objects;

public record Friendship(
    Long id,
    Long userId,
    Long friendId,
    Instant createdAt
) {
    public Friendship {
        Objects.requireNonNull(userId, "User ID cannot be null");
        Objects.requireNonNull(friendId, "Friend ID cannot be null");
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
