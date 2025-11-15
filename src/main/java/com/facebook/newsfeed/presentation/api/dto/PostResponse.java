package com.facebook.newsfeed.presentation.api.dto;

import com.facebook.newsfeed.domain.entity.Post;

import java.time.Instant;

public record PostResponse(
    Long id,
    Long userId,
    String content,
    String mediaUrl,
    Instant createdAt,
    Instant updatedAt,
    long likeCount,
    long commentCount
) {
    public static PostResponse from(Post post) {
        return new PostResponse(
            post.getId(),
            post.getUserId(),
            post.getContent(),
            post.getMediaUrl(),
            post.getCreatedAt(),
            post.getUpdatedAt(),
            post.getLikeCount(),
            post.getCommentCount()
        );
    }
}
