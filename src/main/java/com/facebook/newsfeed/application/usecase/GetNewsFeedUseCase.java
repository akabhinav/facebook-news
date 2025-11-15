package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.entity.Post;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.domain.repository.FriendshipRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class GetNewsFeedUseCase {
    private static final int DEFAULT_FEED_SIZE = 50;
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final PostRepository postRepository;
    private final FriendshipRepository friendshipRepository;
    private final CacheRepository cacheRepository;

    public GetNewsFeedUseCase(PostRepository postRepository,
                              FriendshipRepository friendshipRepository,
                              CacheRepository cacheRepository) {
        this.postRepository = postRepository;
        this.friendshipRepository = friendshipRepository;
        this.cacheRepository = cacheRepository;
    }

    public List<Post> execute(Long userId, int page, int size) {
        String cacheKey = "feed:" + userId + ":" + page + ":" + size;

        // Try cache first
        var cachedFeed = cacheRepository.get(cacheKey, List.class);
        if (cachedFeed.isPresent()) {
            return (List<Post>) cachedFeed.get();
        }

        // Get friend IDs
        List<Long> friendIds = friendshipRepository.findFriendIdsByUserId(userId);

        // Include user's own posts
        List<Long> userIds = new ArrayList<>(friendIds);
        userIds.add(userId);

        // Fetch posts with pagination
        long offset = (long) page * size;
        List<Post> posts = postRepository.findByUserIds(userIds, size, offset);

        // Cache the result
        cacheRepository.set(cacheKey, posts, CACHE_TTL);

        return posts;
    }
}
