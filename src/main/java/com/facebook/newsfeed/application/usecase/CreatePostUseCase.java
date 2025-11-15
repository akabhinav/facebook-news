package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.entity.Post;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class CreatePostUseCase {
    private final PostRepository postRepository;
    private final CacheRepository cacheRepository;

    public CreatePostUseCase(PostRepository postRepository, CacheRepository cacheRepository) {
        this.postRepository = postRepository;
        this.cacheRepository = cacheRepository;
    }

    public Post execute(Long userId, String content, String mediaUrl) {
        var post = new Post(
            null,
            userId,
            content,
            mediaUrl,
            Instant.now(),
            Instant.now(),
            0,
            0
        );

        var savedPost = postRepository.save(post);

        // Invalidate user's feed cache
        cacheRepository.delete("feed:" + userId);

        return savedPost;
    }
}
