package com.facebook.newsfeed.application.usecase;

import com.facebook.newsfeed.domain.entity.Comment;
import com.facebook.newsfeed.domain.repository.CommentRepository;
import com.facebook.newsfeed.domain.repository.PostRepository;
import com.facebook.newsfeed.domain.repository.CacheRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CreateCommentUseCase {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final CacheRepository cacheRepository;

    public CreateCommentUseCase(CommentRepository commentRepository,
                               PostRepository postRepository,
                               CacheRepository cacheRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.cacheRepository = cacheRepository;
    }

    public Comment execute(Long postId, Long userId, String content) {
        var comment = new Comment(
            null,
            postId,
            userId,
            content,
            Instant.now()
        );

        var savedComment = commentRepository.save(comment);

        // Update post comment count
        postRepository.findById(postId).ifPresent(post -> {
            post.incrementCommentCount();
            postRepository.save(post);
        });

        // Invalidate cache
        cacheRepository.deletePattern("feed:*");

        return savedComment;
    }
}
