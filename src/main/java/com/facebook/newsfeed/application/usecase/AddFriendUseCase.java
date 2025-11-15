package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.entity.Friendship;
import com.facebook.newsfeed.domain.repository.FriendshipRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AddFriendUseCase {
    private final FriendshipRepository friendshipRepository;
    private final CacheRepository cacheRepository;

    public AddFriendUseCase(FriendshipRepository friendshipRepository,
                           CacheRepository cacheRepository) {
        this.friendshipRepository = friendshipRepository;
        this.cacheRepository = cacheRepository;
    }

    public void execute(Long userId, Long friendId) {
        // Create bidirectional friendship
        if (!friendshipRepository.existsByUserIdAndFriendId(userId, friendId)) {
            friendshipRepository.save(new Friendship(null, userId, friendId, Instant.now()));
        }

        if (!friendshipRepository.existsByUserIdAndFriendId(friendId, userId)) {
            friendshipRepository.save(new Friendship(null, friendId, userId, Instant.now()));
        }

        // Invalidate both users' feeds
        cacheRepository.deletePattern("feed:" + userId + "*");
        cacheRepository.deletePattern("feed:" + friendId + "*");
    }
}
