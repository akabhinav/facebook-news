package com.facebook.newsfeed.domain.repository;

import com.facebook.newsfeed.domain.entity.Post;
import java.util.List;
import java.util.Optional;

public interface PostRepository {
    Post save(Post post);
    Optional<Post> findById(Long id);
    List<Post> findByUserId(Long userId, int limit);
    List<Post> findByUserIds(List<Long> userIds, int limit, long offset);
    void deleteById(Long id);
    long countByUserId(Long userId);
}
