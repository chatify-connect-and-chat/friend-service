package com.friendservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.friendservice.dto.UserDTO;
import com.friendservice.entity.FriendRequest;
import com.friendservice.entity.FriendRequestStatus;
import com.friendservice.repository.FriendRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FriendRequestService {

    @Autowired
    private FriendRequestRepository friendRequestRepository;

    // Send a new friend request
    public FriendRequest sendFriendRequest(Long senderId, Long receiverId) {
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("You cannot send a request to yourself");
        }

        friendRequestRepository.findBySenderIdAndReceiverId(senderId, receiverId)
                .ifPresent(req -> {
                    throw new RuntimeException("Friend request already sent or exists");
                });

        FriendRequest request = new FriendRequest();
        request.setSenderId(senderId);
        request.setReceiverId(receiverId);
        request.setStatus(FriendRequestStatus.PENDING);
        request.setCreatedAt(Instant.now());

        return friendRequestRepository.save(request);
    }

    // Accept a friend request
    public FriendRequest acceptFriendRequest(Long requestId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(FriendRequestStatus.ACCEPTED);
        return friendRequestRepository.save(request);
    }

    // Reject a friend request
    public FriendRequest rejectFriendRequest(Long requestId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(FriendRequestStatus.REJECTED);
        return friendRequestRepository.save(request);
    }

    // Get all pending requests for a user
    public List<FriendRequest> getPendingRequests(Long userId) {
        return friendRequestRepository.findByReceiverIdAndStatus(userId, FriendRequestStatus.PENDING);
    }

    // Get all accepted friends for a user
    public List<UserDTO> getFriends(Long userId) {
        List<FriendRequest> accepted = friendRequestRepository.findAcceptedFriends(userId);

        List<Long> friendIds = accepted.stream()
            .map(req -> req.getSenderId().equals(userId) ? req.getReceiverId() : req.getSenderId())
            .collect(Collectors.toList());

        ObjectMapper mapper = new ObjectMapper();
        List<UserDTO> friendDetails = new ArrayList<>();

        for (Long id : friendIds) {
            try {
                URL url = new URL("http://localhost:8081/auth/users/" + id);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    UserDTO user = mapper.readValue(conn.getInputStream(), UserDTO.class);
                    friendDetails.add(user);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return friendDetails;
    }
}
