package com.facebook.newsfeed.presentation.api.dto;

import java.util.List;

public record FeedResponse(
    List<PostResponse> posts,
    int page,
    int size,
    boolean hasMore
) {}
