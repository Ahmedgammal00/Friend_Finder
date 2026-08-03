package com.friendfinder.like.dto;

public record PostLikeResponse(Long postId, long likesCount, boolean likedByCurrentUser) {
}
