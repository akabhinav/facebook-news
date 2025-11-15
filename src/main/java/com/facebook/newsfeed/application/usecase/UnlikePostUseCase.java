package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.repository.LikeRepository;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

@Service
public class UnlikePostUseCase {
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final CacheRepository cacheRepository;

    public UnlikePostUseCase(LikeRepository likeRepository,
                            PostRepository postRepository,
                            CacheRepository cacheRepository) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.cacheRepository = cacheRepository;
    }

    public void execute(Long postId, Long userId) {
        // Delete like
        likeRepository.deleteByPostIdAndUserId(postId, userId);

        // Update post like count
        postRepository.findById(postId).ifPresent(post -> {
            post.decrementLikeCount();
            postRepository.save(post);
        });

        // Invalidate cache
        cacheRepository.deletePattern("feed:*");
    }
}
