package com.friendservice.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "friend_requests",
       indexes = {
    		   @Index(name = "idx_receiver_status", columnList = "receiverId,status"),
    		   @Index(name = "idx_sender_status", columnList = "senderId,status")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendRequest
{
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long senderId;   // user id of the requester

    @Column(nullable = false)
    private Long receiverId; // user id of the target

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private FriendRequestStatus status = FriendRequestStatus.PENDING;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
