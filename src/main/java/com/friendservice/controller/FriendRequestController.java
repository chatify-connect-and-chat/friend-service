package com.friendservice.controller;

import com.friendservice.dto.UserDTO;
import com.friendservice.entity.FriendRequest;
import com.friendservice.service.FriendRequestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/friends")
@CrossOrigin(origins = "http://localhost:5173")
public class FriendRequestController {

    @Autowired
    private FriendRequestService friendRequestService;

    // Send a friend request
    @PostMapping("/request")
    public FriendRequest sendRequest(@RequestParam Long senderId, @RequestParam Long receiverId) {
        return friendRequestService.sendFriendRequest(senderId, receiverId);
    }

    // Get all pending requests received
    @GetMapping("/pending/{userId}")
    public List<FriendRequest> getPendingRequests(@PathVariable Long userId) {
        return friendRequestService.getPendingRequests(userId);
    }

    // Get all accepted friends
    @GetMapping("/accepted/{userId}")
    public List<UserDTO> getFriends(@PathVariable Long userId) {
        return friendRequestService.getFriends(userId);
    }


    // Accept a request
    @PostMapping("/accept/{requestId}")
    public String acceptRequest(@PathVariable Long requestId) {
        friendRequestService.acceptFriendRequest(requestId);
        return "Friend request accepted";
    }

    // Decline a request
    @PostMapping("/decline/{requestId}")
    public String declineRequest(@PathVariable Long requestId) {
        friendRequestService.rejectFriendRequest(requestId);
        return "Friend request declined";
    }
}
