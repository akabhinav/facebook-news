package com.facebook.newsfeed.presentation.api.controller;

import com.facebook.newsfeed.application.usecase.AddFriendUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/friendships")
public class FriendshipController {
    private final AddFriendUseCase addFriendUseCase;

    public FriendshipController(AddFriendUseCase addFriendUseCase) {
        this.addFriendUseCase = addFriendUseCase;
    }

    @PostMapping
    public ResponseEntity<Void> addFriend(
            @RequestParam Long userId,
            @RequestParam Long friendId) {
        addFriendUseCase.execute(userId, friendId);
        return ResponseEntity.ok().build();
    }
}
