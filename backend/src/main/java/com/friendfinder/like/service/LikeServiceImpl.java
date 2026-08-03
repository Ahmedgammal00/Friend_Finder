package com.friendfinder.like.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.like.dto.PostLikeResponse;
import com.friendfinder.like.model.PostLike;
import com.friendfinder.like.repository.PostLikeRepository;
import com.friendfinder.notification.model.NotificationType;
import com.friendfinder.notification.service.NotificationService;
import com.friendfinder.post.model.Post;
import com.friendfinder.post.model.PostStatus;
import com.friendfinder.post.repository.PostRepository;
import com.friendfinder.user.model.AppUser;
import com.friendfinder.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final PostLikeRepository likeRepository;
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional
    public PostLikeResponse like(String username, Long postId) {
        Post post = ensureActivePost(postId);
        AppUser user = getUser(username);
        if (!likeRepository.existsByPostPostIdAndUserUserId(postId, user.getUserId())) {
            likeRepository.save(new PostLike(post, user));
            activityLogService.record(user, ActivityAction.LIKE_POST, "POST", postId, "{}");
            notificationService.create(
                    post.getAuthor(),
                    user,
                    NotificationType.POST_LIKE,
                    "POST",
                    post.getPostId(),
                    user.getFullName() + " liked your post."
            );
        }
        return response(postId, user.getUserId());
    }

    @Override
    @Transactional
    public PostLikeResponse unlike(String username, Long postId) {
        ensureActivePost(postId);
        AppUser user = getUser(username);
        likeRepository.findByPostPostIdAndUserUserId(postId, user.getUserId())
                .ifPresent(likeRepository::delete);
        activityLogService.record(user, ActivityAction.UNLIKE_POST, "POST", postId, "{}");
        return response(postId, user.getUserId());
    }

    private PostLikeResponse response(Long postId, Long userId) {
        return new PostLikeResponse(
                postId,
                likeRepository.countByPostPostId(postId),
                likeRepository.existsByPostPostIdAndUserUserId(postId, userId)
        );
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
