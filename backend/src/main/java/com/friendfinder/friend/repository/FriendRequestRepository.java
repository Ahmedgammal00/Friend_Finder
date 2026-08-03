package com.friendfinder.friend.repository;

import com.friendfinder.friend.model.FriendRequest;
import com.friendfinder.friend.model.FriendRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    @Query("""
            select r
            from FriendRequest r
            where r.status = :status
              and ((r.sender.userId = :firstUserId and r.receiver.userId = :secondUserId)
                or (r.sender.userId = :secondUserId and r.receiver.userId = :firstUserId))
            """)
    Optional<FriendRequest> findBetweenWithStatus(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId,
            @Param("status") FriendRequestStatus status
    );

    @Query("""
            select r
            from FriendRequest r
            where r.requestId = :requestId
              and r.receiver.userId = :receiverId
            """)
    Optional<FriendRequest> findForReceiver(
            @Param("requestId") Long requestId,
            @Param("receiverId") Long receiverId
    );

    Page<FriendRequest> findByReceiverUserIdAndStatusOrderByCreatedAtDesc(
            Long receiverId,
            FriendRequestStatus status,
            Pageable pageable
    );

    Page<FriendRequest> findBySenderUserIdAndStatusOrderByCreatedAtDesc(
            Long senderId,
            FriendRequestStatus status,
            Pageable pageable
    );
}
