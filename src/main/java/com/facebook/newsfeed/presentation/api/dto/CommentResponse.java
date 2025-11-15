package com.facebook.newsfeed.presentation.api.dto;

import com.facebook.newsfeed.domain.entity.Comment;

import java.time.Instant;

public record CommentResponse(
    Long id,
    Long postId,
    Long userId,
    String content,
    Instant createdAt
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
            comment.getId(),
            comment.getPostId(),
            comment.getUserId(),
            comment.getContent(),
            comment.getCreatedAt()
        );
    }
}
