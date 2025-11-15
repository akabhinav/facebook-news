package com.facebook.newsfeed.infrastructure.persistence.jpa;

import com.facebook.newsfeed.infrastructure.persistence.entity.FriendshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaFriendshipRepository extends JpaRepository<FriendshipEntity, Long> {
    @Query("SELECT f.friendId FROM FriendshipEntity f WHERE f.userId = :userId")
    List<Long> findFriendIdsByUserId(@Param("userId") Long userId);

    void deleteByUserIdAndFriendId(Long userId, Long friendId);
    boolean existsByUserIdAndFriendId(Long userId, Long friendId);
}
