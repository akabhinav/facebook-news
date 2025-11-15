package com.facebook.newsfeed.presentation.api.controller;

import com.facebook.newsfeed.application.usecase.CreateCommentUseCase;
import com.facebook.newsfeed.presentation.api.dto.CommentResponse;
import com.facebook.newsfeed.presentation.api.dto.CreateCommentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {
    private final CreateCommentUseCase createCommentUseCase;

    public CommentController(CreateCommentUseCase createCommentUseCase) {
        this.createCommentUseCase = createCommentUseCase;
    }

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest request) {
        var comment = createCommentUseCase.execute(
            postId,
            request.userId(),
            request.content()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(CommentResponse.from(comment));
    }
}
