package com.friendfinder.comment.service;

import com.friendfinder.comment.dto.CommentResponse;
import com.friendfinder.comment.dto.CreateCommentRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {

    Page<CommentResponse> getComments(Long postId, Pageable pageable);

    CommentResponse addComment(String username, Long postId, CreateCommentRequest request);

    void deleteComment(String username, Long commentId);
}
