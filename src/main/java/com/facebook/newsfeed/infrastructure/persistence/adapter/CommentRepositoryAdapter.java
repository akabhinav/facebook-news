package com.facebook.newsfeed.infrastructure.persistence.adapter;

import com.facebook.newsfeed.domain.entity.Comment;
import com.facebook.newsfeed.domain.repository.CommentRepository;
import com.facebook.newsfeed.infrastructure.persistence.entity.CommentEntity;
import com.facebook.newsfeed.infrastructure.persistence.jpa.JpaCommentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CommentRepositoryAdapter implements CommentRepository {
    private final JpaCommentRepository jpaRepository;

    public CommentRepositoryAdapter(JpaCommentRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Comment save(Comment comment) {
        var entity = toEntity(comment);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Comment> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Comment> findByPostId(Long postId, int limit) {
        return jpaRepository.findByPostIdOrderByCreatedAtDesc(
            postId,
            PageRequest.of(0, limit)
        ).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long countByPostId(Long postId) {
        return jpaRepository.countByPostId(postId);
    }

    private CommentEntity toEntity(Comment comment) {
        var entity = new CommentEntity();
        entity.setId(comment.getId());
        entity.setPostId(comment.getPostId());
        entity.setUserId(comment.getUserId());
        entity.setContent(comment.getContent());
        entity.setCreatedAt(comment.getCreatedAt());
        return entity;
    }

    private Comment toDomain(CommentEntity entity) {
        return new Comment(
            entity.getId(),
            entity.getPostId(),
            entity.getUserId(),
            entity.getContent(),
            entity.getCreatedAt()
        );
    }
}
