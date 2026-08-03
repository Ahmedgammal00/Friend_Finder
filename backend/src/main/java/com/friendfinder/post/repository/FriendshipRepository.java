package com.friendfinder.post.repository;

import com.friendfinder.post.model.Friendship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Page<Friendship> findByUserOneUserIdOrUserTwoUserId(
            Long userOneId,
            Long userTwoId,
            Pageable pageable
    );

    @Query("""
            select f
            from Friendship f
            where (f.userOne.userId = :firstUserId and f.userTwo.userId = :secondUserId)
               or (f.userOne.userId = :secondUserId and f.userTwo.userId = :firstUserId)
            """)
    Optional<Friendship> findBetween(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId
    );
}
