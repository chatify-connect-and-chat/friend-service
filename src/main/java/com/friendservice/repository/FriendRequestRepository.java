package com.friendservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.friendservice.entity.FriendRequest;
import com.friendservice.entity.FriendRequestStatus;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long>
{
	 // Find pending requests sent to a user
    List<FriendRequest> findByReceiverIdAndStatus(Long receiverId, FriendRequestStatus status);

    // Find pending requests sent by a user
    List<FriendRequest> findBySenderIdAndStatus(Long senderId, FriendRequestStatus status);

    // Check if a request already exists between two users
    Optional<FriendRequest> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    // Get all accepted friendships for a user (either side)
    List<FriendRequest> findBySenderIdAndStatusOrReceiverIdAndStatus(
            Long senderId, FriendRequestStatus status1,
            Long receiverId, FriendRequestStatus status2
    );
    
    @Query("SELECT fr FROM FriendRequest fr " +
            "WHERE (fr.senderId = :userId OR fr.receiverId = :userId) " +
            "AND fr.status = 'ACCEPTED'")
     List<FriendRequest> findAcceptedFriends(@Param("userId") Long userId);
}
