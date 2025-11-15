package com.facebook.newsfeed.domain.repository;

import com.facebook.newsfeed.domain.entity.Comment;
import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    Comment save(Comment comment);
    Optional<Comment> findById(Long id);
    List<Comment> findByPostId(Long postId, int limit);
    void deleteById(Long id);
    long countByPostId(Long postId);
}
