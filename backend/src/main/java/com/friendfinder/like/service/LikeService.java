package com.friendfinder.like.service;

import com.friendfinder.like.dto.PostLikeResponse;

public interface LikeService {

    PostLikeResponse like(String username, Long postId);

    PostLikeResponse unlike(String username, Long postId);
}
