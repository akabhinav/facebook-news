package com.facebook.newsfeed.infrastructure.persistence.adapter;

import com.facebook.newsfeed.domain.entity.Like;
import com.facebook.newsfeed.domain.repository.LikeRepository;
import com.facebook.newsfeed.infrastructure.persistence.entity.LikeEntity;
import com.facebook.newsfeed.infrastructure.persistence.jpa.JpaLikeRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class LikeRepositoryAdapter implements LikeRepository {
    private final JpaLikeRepository jpaRepository;

    public LikeRepositoryAdapter(JpaLikeRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Like save(Like like) {
        var entity = toEntity(like);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Like> findByPostIdAndUserId(Long postId, Long userId) {
        return jpaRepository.findByPostIdAndUserId(postId, userId)
            .map(this::toDomain);
    }

    @Override
    @Transactional
    public void deleteByPostIdAndUserId(Long postId, Long userId) {
        jpaRepository.deleteByPostIdAndUserId(postId, userId);
    }

    @Override
    public long countByPostId(Long postId) {
        return jpaRepository.countByPostId(postId);
    }

    @Override
    public boolean existsByPostIdAndUserId(Long postId, Long userId) {
        return jpaRepository.existsByPostIdAndUserId(postId, userId);
    }

    private LikeEntity toEntity(Like like) {
        var entity = new LikeEntity();
        entity.setId(like.id());
        entity.setPostId(like.postId());
        entity.setUserId(like.userId());
        entity.setCreatedAt(like.createdAt());
        return entity;
    }

    private Like toDomain(LikeEntity entity) {
        return new Like(
            entity.getId(),
            entity.getPostId(),
            entity.getUserId(),
            entity.getCreatedAt()
        );
    }
}
