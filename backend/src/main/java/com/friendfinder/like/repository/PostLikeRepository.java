package com.friendfinder.like.repository;

import com.friendfinder.like.model.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByPostPostIdAndUserUserId(Long postId, Long userId);

    boolean existsByPostPostIdAndUserUserId(Long postId, Long userId);

    long countByPostPostId(Long postId);
}
