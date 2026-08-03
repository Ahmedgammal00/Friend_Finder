package com.friendfinder.post.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.service.ActivityLogService;
import com.friendfinder.comment.repository.CommentRepository;
import com.friendfinder.like.repository.PostLikeRepository;
import com.friendfinder.media.model.MediaFile;
import com.friendfinder.media.model.MediaUsageType;
import com.friendfinder.media.repository.MediaFileRepository;
import com.friendfinder.post.dto.CreatePostRequest;
import com.friendfinder.post.dto.PostResponse;
import com.friendfinder.post.dto.UpdatePostRequest;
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

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final AppUserRepository userRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final MediaFileRepository mediaFileRepository;
    private final ActivityLogService activityLogService;

    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getFeed(String username, Pageable pageable) {
        AppUser user = getUser(username);
        return postRepository.findFeedForUser(user.getUserId(), PostStatus.ACTIVE, pageable)
                .map(post -> PostResponse.from(
                        post,
                        likeRepository.countByPostPostId(post.getPostId()),
                        commentRepository.countByPostPostId(post.getPostId()),
                        likeRepository.existsByPostPostIdAndUserUserId(post.getPostId(), user.getUserId())
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getUserPosts(Long authorId, Long viewerId, Pageable pageable) {
        return postRepository.findByAuthorIdAndStatus(authorId, PostStatus.ACTIVE, pageable)
                .map(post -> PostResponse.from(
                        post,
                        likeRepository.countByPostPostId(post.getPostId()),
                        commentRepository.countByPostPostId(post.getPostId()),
                        likeRepository.existsByPostPostIdAndUserUserId(post.getPostId(), viewerId)
                ));
    }

    @Override
    @Transactional
    public PostResponse createPost(String username, CreatePostRequest request) {
        AppUser user = getUser(username);
        Post post = new Post(user, request.caption().trim());
        List<Long> mediaIds = request.mediaIds();
        if (mediaIds.size() != mediaIds.stream().distinct().count()) {
            throw new IllegalArgumentException("A media file can only be attached once");
        }

        if (!mediaIds.isEmpty()) {
            List<MediaFile> mediaFiles = mediaFileRepository
                    .findAllByMediaIdInAndOwnerUserIdAndUsageType(mediaIds, user.getUserId(), MediaUsageType.POST);
            Map<Long, MediaFile> mediaById = mediaFiles.stream()
                    .collect(Collectors.toMap(MediaFile::getMediaId, Function.identity()));
            if (mediaById.size() != mediaIds.size()) {
                throw new IllegalArgumentException("One or more media files could not be attached");
            }
            for (int index = 0; index < mediaIds.size(); index++) {
                post.addMedia(mediaById.get(mediaIds.get(index)), index + 1);
            }
        }

        Post savedPost = postRepository.save(post);
        activityLogService.record(user, ActivityAction.CREATE_POST, "POST", savedPost.getPostId(), "{}");
        return PostResponse.from(savedPost);
    }

    @Override
    @Transactional
    public PostResponse updatePost(String username, Long postId, UpdatePostRequest request) {
        AppUser user = getUser(username);
        Post post = getOwnedActivePost(user, postId);
        post.setCaption(request.caption().trim());
        activityLogService.record(user, ActivityAction.EDIT_POST, "POST", postId, "{}");
        return PostResponse.from(post);
    }

    @Override
    @Transactional
    public void deletePost(String username, Long postId) {
        AppUser user = getUser(username);
        Post post = getOwnedActivePost(user, postId);
        post.setStatus(PostStatus.DELETED);
        post.setDeletedAt(Instant.now());
        activityLogService.record(user, ActivityAction.DELETE_POST, "POST", postId, "{}");
    }

    private Post getOwnedActivePost(AppUser user, Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post was not found"));
        if (post.getStatus() != PostStatus.ACTIVE) {
            throw new IllegalArgumentException("The post is not available");
        }
        if (!post.getAuthor().getUserId().equals(user.getUserId())) {
            throw new IllegalArgumentException("Only the post owner can manage it");
        }
        return post;
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User was not found"));
    }
}
