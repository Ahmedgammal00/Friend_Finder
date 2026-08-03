package com.friendfinder.post.repository;

import com.friendfinder.post.model.Post;
import com.friendfinder.post.model.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query(value = """
            select p
            from Post p
            where p.status = :status
              and (
                  p.author.userId = :userId
                  or exists (
                      select f.friendshipId
                      from Friendship f
                      where (f.userOne.userId = :userId and f.userTwo.userId = p.author.userId)
                         or (f.userTwo.userId = :userId and f.userOne.userId = p.author.userId)
                  )
              )
            order by p.createdAt desc
            """,
            countQuery = """
            select count(p)
            from Post p
            where p.status = :status
              and (
                  p.author.userId = :userId
                  or exists (
                      select f.friendshipId
                      from Friendship f
                      where (f.userOne.userId = :userId and f.userTwo.userId = p.author.userId)
                         or (f.userTwo.userId = :userId and f.userOne.userId = p.author.userId)
                  )
              )
            """)
    Page<Post> findFeedForUser(
            @Param("userId") Long userId,
            @Param("status") PostStatus status,
            Pageable pageable
    );

    @Query(value = """
            select p
            from Post p
            where p.author.userId = :authorId
              and p.status = :status
            order by p.createdAt desc
            """,
            countQuery = """
            select count(p)
            from Post p
            where p.author.userId = :authorId
              and p.status = :status
            """)
    Page<Post> findByAuthorIdAndStatus(
            @Param("authorId") Long authorId,
            @Param("status") PostStatus status,
            Pageable pageable
    );
}
