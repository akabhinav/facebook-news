package com.facebook.newsfeed.domain.repository;

import com.facebook.newsfeed.domain.entity.Friendship;
import java.util.List;

public interface FriendshipRepository {
    Friendship save(Friendship friendship);
    List<Long> findFriendIdsByUserId(Long userId);
    void deleteByUserIdAndFriendId(Long userId, Long friendId);
    boolean existsByUserIdAndFriendId(Long userId, Long friendId);
}
