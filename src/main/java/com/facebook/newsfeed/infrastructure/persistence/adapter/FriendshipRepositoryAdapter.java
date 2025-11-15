package com.facebook.newsfeed.infrastructure.persistence.adapter;

import com.facebook.newsfeed.domain.entity.Friendship;
import com.facebook.newsfeed.domain.repository.FriendshipRepository;
import com.facebook.newsfeed.infrastructure.persistence.entity.FriendshipEntity;
import com.facebook.newsfeed.infrastructure.persistence.jpa.JpaFriendshipRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class FriendshipRepositoryAdapter implements FriendshipRepository {
    private final JpaFriendshipRepository jpaRepository;

    public FriendshipRepositoryAdapter(JpaFriendshipRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Friendship save(Friendship friendship) {
        var entity = toEntity(friendship);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Long> findFriendIdsByUserId(Long userId) {
        return jpaRepository.findFriendIdsByUserId(userId);
    }

    @Override
    @Transactional
    public void deleteByUserIdAndFriendId(Long userId, Long friendId) {
        jpaRepository.deleteByUserIdAndFriendId(userId, friendId);
    }

    @Override
    public boolean existsByUserIdAndFriendId(Long userId, Long friendId) {
        return jpaRepository.existsByUserIdAndFriendId(userId, friendId);
    }

    private FriendshipEntity toEntity(Friendship friendship) {
        var entity = new FriendshipEntity();
        entity.setId(friendship.id());
        entity.setUserId(friendship.userId());
        entity.setFriendId(friendship.friendId());
        entity.setCreatedAt(friendship.createdAt());
        return entity;
    }

    private Friendship toDomain(FriendshipEntity entity) {
        return new Friendship(
            entity.getId(),
            entity.getUserId(),
            entity.getFriendId(),
            entity.getCreatedAt()
        );
    }
}
