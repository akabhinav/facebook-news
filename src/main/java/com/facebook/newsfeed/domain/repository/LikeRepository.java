package com.facebook.newsfeed.domain.repository;

import com.facebook.newsfeed.domain.entity.Like;
import java.util.Optional;

public interface LikeRepository {
    Like save(Like like);
    Optional<Like> findByPostIdAndUserId(Long postId, Long userId);
    void deleteByPostIdAndUserId(Long postId, Long userId);
    long countByPostId(Long postId);
    boolean existsByPostIdAndUserId(Long postId, Long userId);
}
