package com.facebook.newsfeed.infrastructure.persistence.adapter;

import com.facebook.newsfeed.domain.entity.Post;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.infrastructure.persistence.entity.PostEntity;
import com.facebook.newsfeed.infrastructure.persistence.jpa.JpaPostRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PostRepositoryAdapter implements PostRepository {
    private final JpaPostRepository jpaRepository;

    public PostRepositoryAdapter(JpaPostRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Post save(Post post) {
        var entity = toEntity(post);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Post> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Post> findByUserId(Long userId, int limit) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(
            userId,
            PageRequest.of(0, limit)
        ).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Post> findByUserIds(List<Long> userIds, int limit, long offset) {
        int page = (int) (offset / limit);
        return jpaRepository.findByUserIdsOrderByCreatedAtDesc(
            userIds,
            PageRequest.of(page, limit)
        ).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long countByUserId(Long userId) {
        return jpaRepository.countByUserId(userId);
    }

    private PostEntity toEntity(Post post) {
        var entity = new PostEntity();
        entity.setId(post.getId());
        entity.setUserId(post.getUserId());
        entity.setContent(post.getContent());
        entity.setMediaUrl(post.getMediaUrl());
        entity.setCreatedAt(post.getCreatedAt());
        entity.setUpdatedAt(post.getUpdatedAt());
        entity.setLikeCount(post.getLikeCount());
        entity.setCommentCount(post.getCommentCount());
        return entity;
    }

    private Post toDomain(PostEntity entity) {
        return new Post(
            entity.getId(),
            entity.getUserId(),
            entity.getContent(),
            entity.getMediaUrl(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getLikeCount(),
            entity.getCommentCount()
        );
    }
}
