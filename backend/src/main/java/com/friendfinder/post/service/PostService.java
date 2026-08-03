package com.friendfinder.post.service;

import com.friendfinder.post.dto.CreatePostRequest;
import com.friendfinder.post.dto.PostResponse;
import com.friendfinder.post.dto.UpdatePostRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {

    Page<PostResponse> getFeed(String username, Pageable pageable);

    Page<PostResponse> getUserPosts(Long authorId, Long viewerId, Pageable pageable);

    PostResponse createPost(String username, CreatePostRequest request);

    PostResponse updatePost(String username, Long postId, UpdatePostRequest request);

    void deletePost(String username, Long postId);
}
