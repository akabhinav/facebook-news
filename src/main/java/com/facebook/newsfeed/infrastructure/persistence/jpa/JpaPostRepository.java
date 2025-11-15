package com.facebook.newsfeed.infrastructure.persistence.jpa;

import com.facebook.newsfeed.infrastructure.persistence.entity.PostEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaPostRepository extends JpaRepository<PostEntity, Long> {
    List<PostEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT p FROM PostEntity p WHERE p.userId IN :userIds ORDER BY p.createdAt DESC")
    List<PostEntity> findByUserIdsOrderByCreatedAtDesc(@Param("userIds") List<Long> userIds, Pageable pageable);

    long countByUserId(Long userId);
}
