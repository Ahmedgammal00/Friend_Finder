package com.friendfinder.comment.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.comment.dto.CommentResponse;
import com.friendfinder.comment.dto.CreateCommentRequest;
import com.friendfinder.comment.model.Comment;
import com.friendfinder.comment.repository.CommentRepository;
import com.friendfinder.notification.model.NotificationType;
import com.friendfinder.notification.service.NotificationService;
import com.friendfinder.post.model.Post;
import com.friendfinder.post.model.PostStatus;
import com.friendfinder.post.repository.PostRepository;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional(readOnly = true)
    public Page<CommentResponse> getComments(Long postId, Pageable pageable) {
        ensureActivePost(postId);
        return commentRepository.findByPostPostIdOrderByCreatedAtAsc(postId, pageable)
                .map(CommentResponse::from);
    }

    @Override
    @Transactional
    public CommentResponse addComment(String username, Long postId, CreateCommentRequest request) {
        Post post = ensureActivePost(postId);
        AppUser author = getUser(username);
        Comment comment = commentRepository.save(new Comment(post, author, request.content().trim()));
        activityLogService.record(author, ActivityAction.CREATE_COMMENT, "COMMENT", comment.getCommentId(), "{}");
        notificationService.create(
                post.getAuthor(),
                author,
                NotificationType.POST_COMMENT,
                "COMMENT",
                comment.getCommentId(),
                author.getFullName() + " commented on your post."
        );
        return CommentResponse.from(comment);
    }

    @Override
    @Transactional
    public void deleteComment(String username, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment was not found"));
        if (!comment.getAuthor().getUsername().equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Only the comment owner can delete it");
        }
        commentRepository.delete(comment);
        activityLogService.record(comment.getAuthor(), ActivityAction.DELETE_COMMENT, "COMMENT", commentId, "{}");
    }

    private Post ensureActivePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post was not found"));
        if (post.getStatus() != PostStatus.ACTIVE) {
            throw new IllegalArgumentException("The post is not available");
        }
        return post;
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
