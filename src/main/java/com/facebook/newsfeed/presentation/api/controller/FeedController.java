package com.facebook.newsfeed.presentation.api.controller;

import com.facebook.newsfeed.application.usecase.GetNewsFeedUseCase;
import com.facebook.newsfeed.presentation.api.dto.FeedResponse;
import com.facebook.newsfeed.presentation.api.dto.PostResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feed")
public class FeedController {
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final GetNewsFeedUseCase getNewsFeedUseCase;

    public FeedController(GetNewsFeedUseCase getNewsFeedUseCase) {
        this.getNewsFeedUseCase = getNewsFeedUseCase;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<FeedResponse> getNewsFeed(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        int pageSize = size > 0 && size <= 100 ? size : DEFAULT_PAGE_SIZE;

        var posts = getNewsFeedUseCase.execute(userId, page, pageSize);
        var postResponses = posts.stream()
            .map(PostResponse::from)
            .toList();

        var response = new FeedResponse(
            postResponses,
            page,
            pageSize,
            posts.size() == pageSize
        );

        return ResponseEntity.ok(response);
    }
}
