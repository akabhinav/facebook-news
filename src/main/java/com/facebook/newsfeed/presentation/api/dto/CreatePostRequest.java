package com.facebook.newsfeed.presentation.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
    @NotNull(message = "User ID is required")
    Long userId,

    @NotBlank(message = "Content is required")
    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    String content,

    @Size(max = 500, message = "Media URL must not exceed 500 characters")
    String mediaUrl
) {}
