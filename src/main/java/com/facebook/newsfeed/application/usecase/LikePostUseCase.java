package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.entity.Like;
import com.facebook.newsfeed.domain.repository.LikeRepository;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class LikePostUseCase {
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final CacheRepository cacheRepository;

    public LikePostUseCase(LikeRepository likeRepository,
                          PostRepository postRepository,
                          CacheRepository cacheRepository) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.cacheRepository = cacheRepository;
    }

    public void execute(Long postId, Long userId) {
        // Check if already liked
        if (likeRepository.existsByPostIdAndUserId(postId, userId)) {
            return;
        }

        // Create like
        var like = new Like(null, postId, userId, Instant.now());
        likeRepository.save(like);

        // Update post like count
        postRepository.findById(postId).ifPresent(post -> {
            post.incrementLikeCount();
            postRepository.save(post);
        });

        // Invalidate cache
        cacheRepository.deletePattern("feed:*");
    }
}
