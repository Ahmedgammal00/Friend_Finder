package com.friendfinder.user.repository;

import com.friendfinder.user.model.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsernameIgnoreCase(String username);

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    Page<AppUser> findDistinctByUserIdNotAndUsernameContainingIgnoreCaseOrUserIdNotAndFullNameContainingIgnoreCase(
            Long currentUserId,
            String username,
            Long currentUserIdForFullName,
            String fullName,
            Pageable pageable
    );

    @Query("""
            select u
            from AppUser u
            where u.userId <> :currentUserId
              and u.username like :term
            order by u.createdAt desc
            """)
    Page<AppUser> searchUsers(
            @Param("currentUserId") Long currentUserId,
            @Param("term") String term,
            Pageable pageable
    );

    @Query("""
            select u
            from AppUser u
            where u.userId <> :currentUserId
              and not exists (
                  select f.friendshipId
                  from Friendship f
                  where (f.userOne.userId = :currentUserId and f.userTwo.userId = u.userId)
                     or (f.userTwo.userId = :currentUserId and f.userOne.userId = u.userId)
              )
              and not exists (
                  select r.requestId
                  from FriendRequest r
                  where r.status = com.friendfinder.friend.model.FriendRequestStatus.PENDING
                    and ((r.sender.userId = :currentUserId and r.receiver.userId = u.userId)
                      or (r.receiver.userId = :currentUserId and r.sender.userId = u.userId))
              )
            order by u.createdAt desc
            """)
    Page<AppUser> findSuggestedUsers(@Param("currentUserId") Long currentUserId, Pageable pageable);
}
