package com.facebook.newsfeed.presentation.api.controller;

import com.facebook.newsfeed.application.usecase.LikePostUseCase;
import com.facebook.newsfeed.application.usecase.UnlikePostUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
public class LikeController {
    private final LikePostUseCase likePostUseCase;
    private final UnlikePostUseCase unlikePostUseCase;

    public LikeController(LikePostUseCase likePostUseCase,
                         UnlikePostUseCase unlikePostUseCase) {
        this.likePostUseCase = likePostUseCase;
        this.unlikePostUseCase = unlikePostUseCase;
    }

    @PostMapping
    public ResponseEntity<Void> likePost(
            @PathVariable Long postId,
            @RequestParam Long userId) {
        likePostUseCase.execute(postId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> unlikePost(
            @PathVariable Long postId,
            @RequestParam Long userId) {
        unlikePostUseCase.execute(postId, userId);
        return ResponseEntity.noContent().build();
    }
}
