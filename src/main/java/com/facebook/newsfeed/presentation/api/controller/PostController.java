package com.facebook.newsfeed.presentation.api.controller;

import com.facebook.newsfeed.application.usecase.CreatePostUseCase;
import com.facebook.newsfeed.presentation.api.dto.CreatePostRequest;
import com.facebook.newsfeed.presentation.api.dto.PostResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final CreatePostUseCase createPostUseCase;

    public PostController(CreatePostUseCase createPostUseCase) {
        this.createPostUseCase = createPostUseCase;
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody CreatePostRequest request) {
        var post = createPostUseCase.execute(
            request.userId(),
            request.content(),
            request.mediaUrl()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(PostResponse.from(post));
    }
}
