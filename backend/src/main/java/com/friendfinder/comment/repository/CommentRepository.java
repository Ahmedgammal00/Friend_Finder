package com.friendfinder.comment.repository;

import com.friendfinder.comment.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByPostPostIdOrderByCreatedAtAsc(Long postId, Pageable pageable);

    long countByPostPostId(Long postId);
}
