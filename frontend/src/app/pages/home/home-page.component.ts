import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { switchMap } from 'rxjs';

import { AuthService } from '../../core/api/auth.service';
import { ApiComment, ApiPost } from '../../core/api/api.models';
import { SocialApiService } from '../../core/api/social-api.service';
import { activityItems, composerActions, featurePost as fallbackPost, followItems, menuItems, profile as fallbackProfile } from '../../core/social-data';
import { FeaturePost } from '../../core/social.models';
import { LeftSidebarComponent } from '../../layout/left-sidebar/left-sidebar.component';
import { RightRailComponent } from '../../layout/right-rail/right-rail.component';
import { PostCardComponent } from '../../feed/post-card/post-card.component';
import { PostComposerComponent, PublishPostEvent } from '../../feed/post-composer/post-composer.component';
import { avatarUrl } from '../../core/avatar';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [LeftSidebarComponent, RightRailComponent, PostCardComponent, PostComposerComponent],
  templateUrl: './home-page.component.html'
})
export class HomePageComponent implements OnInit {
  profile = { ...fallbackProfile };
  readonly menuItems = menuItems;
  readonly followItems = followItems;
  readonly activityItems = activityItems;
  readonly composerActions = composerActions;
  posts: FeaturePost[] = [{ ...fallbackPost }];
  feedLoading = false;
  loadingMore = false;
  hasMorePosts = false;
  currentPage = 0;
  publishing = false;
  apiNotice = '';

  constructor(
    readonly authService: AuthService,
    private readonly socialApi: SocialApiService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.currentUser;
    if (!this.authService.isAuthenticated) {
      return;
    }

    if (user) {
      this.profile = {
        ...this.profile,
        name: user.fullName,
        avatarUrl: avatarUrl(user.profilePhotoUrl, user.fullName)
      };
    }

    this.socialApi.getFriends(0, 1).subscribe({
      next: response => {
        this.profile = {
          ...this.profile,
          followers: `${response.totalElements} friends`
        };
      },
      error: () => {
        this.profile = {
          ...this.profile,
          followers: '0 friends'
        };
      }
    });

    this.feedLoading = true;
    this.socialApi.getFeed(0, 10).subscribe({
      next: response => {
        this.feedLoading = false;
        this.posts = response.content.length > 0
          ? response.content.map(post => this.toFeaturePost(post))
          : [];
        this.currentPage = response.number;
        this.hasMorePosts = !response.last;
      },
      error: () => {
        this.feedLoading = false;
        this.posts = [{ ...fallbackPost }];
        this.apiNotice = 'The live feed is unavailable. Showing the design preview for now.';
      }
    });
  }

  loadMorePosts(): void {
    if (this.loadingMore || !this.hasMorePosts) {
      return;
    }

    this.loadingMore = true;
    this.socialApi.getFeed(this.currentPage + 1, 10).subscribe({
      next: response => {
        this.posts = [
          ...this.posts,
          ...response.content.map(post => this.toFeaturePost(post))
        ];
        this.currentPage = response.number;
        this.hasMorePosts = !response.last;
        this.loadingMore = false;
      },
      error: () => {
        this.loadingMore = false;
        this.apiNotice = 'More posts could not be loaded right now.';
      }
    });
  }

  publishPost(event: PublishPostEvent): void {
    if (!this.authService.isAuthenticated) {
      void this.router.navigateByUrl('/login');
      return;
    }

    this.publishing = true;
    this.apiNotice = event.mediaFile ? 'Uploading your media...' : '';
    const publish$ = event.mediaFile && event.mediaType
      ? this.socialApi.uploadMedia(event.mediaFile, event.mediaType).pipe(
          switchMap(media => this.socialApi.createPost(event.caption, [media.id]))
        )
      : this.socialApi.createPost(event.caption);

    publish$.subscribe({
      next: response => {
        this.publishing = false;
        this.posts = [this.toFeaturePost(response), ...this.posts];
        this.apiNotice = '';
      },
      error: () => {
        this.publishing = false;
        this.apiNotice = 'The post could not be published. Please try again.';
      }
    });
  }

  toggleLike(post: FeaturePost): void {
    if (!post.id || !this.authService.isAuthenticated) {
      if (!this.authService.isAuthenticated) {
        void this.router.navigateByUrl('/login');
      }
      return;
    }

    const request$ = post.likedByCurrentUser
      ? this.socialApi.unlikePost(post.id)
      : this.socialApi.likePost(post.id);

    request$.subscribe({
      next: response => {
        post.likes = response.likesCount;
        post.likedByCurrentUser = response.likedByCurrentUser;
      },
      error: () => {
        this.apiNotice = 'The reaction could not be updated. Please try again.';
      }
    });
  }

  addComment(event: { post: FeaturePost; content: string }): void {
    if (!this.authService.isAuthenticated) {
      void this.router.navigateByUrl('/login');
      return;
    }
    if (!event.post.id) {
      return;
    }

    this.socialApi.addComment(event.post.id, event.content).subscribe({
      next: comment => {
        event.post.commentsCount = (event.post.commentsCount ?? event.post.commentsPreview.length) + 1;
        event.post.commentsPreview = [
          ...event.post.commentsPreview,
          this.toCommentPreview(comment)
        ];
      },
      error: () => {
        this.apiNotice = 'The comment could not be added. Please try again.';
      }
    });
  }

  editPost(event: { post: FeaturePost; caption: string }): void {
    if (!event.post.id) {
      return;
    }
    this.socialApi.updatePost(event.post.id, event.caption).subscribe({
      next: updated => {
        event.post.content = updated.caption;
        event.post.timeLabel = 'Edited just now';
        this.apiNotice = '';
      },
      error: error => {
        this.apiNotice = error?.error?.message ?? 'The post could not be edited.';
      }
    });
  }

  deletePost(post: FeaturePost): void {
    if (!post.id) {
      return;
    }
    this.socialApi.deletePost(post.id).subscribe({
      next: () => {
        this.posts = this.posts.filter(item => item.id !== post.id);
        this.apiNotice = '';
      },
      error: error => {
        this.apiNotice = error?.error?.message ?? 'The post could not be deleted.';
      }
    });
  }

  private toFeaturePost(post: ApiPost): FeaturePost {
    return {
      id: post.id,
      authorId: post.authorId,
      author: post.authorFullName || post.authorUsername,
      badge: 'following',
      avatarUrl: avatarUrl(post.authorProfilePhotoUrl, post.authorFullName || post.authorUsername),
      tone: fallbackPost.tone,
      timeLabel: this.relativeTime(post.createdAt),
      content: post.caption,
      imageUrl: fallbackPost.imageUrl,
      mediaUrl: post.media?.[0]?.url,
      mediaType: post.media?.[0]?.mediaType,
      likes: post.likesCount,
      dislikes: 0,
      commentsCount: post.commentsCount,
      likedByCurrentUser: post.likedByCurrentUser,
      commentsPreview: []
    };
  }

  private toCommentPreview(comment: ApiComment) {
    return {
      authorId: comment.authorId,
      author: comment.authorFullName || comment.authorUsername,
      text: comment.content,
      avatar: (comment.authorFullName || comment.authorUsername).charAt(0).toUpperCase(),
      tone: fallbackPost.tone
    };
  }

  private relativeTime(createdAt?: string | null): string {
    if (!createdAt) {
      return 'Published just now';
    }

    const minutes = Math.max(0, Math.floor((Date.now() - new Date(createdAt).getTime()) / 60_000));
    if (minutes < 1) {
      return 'Published just now';
    }
    if (minutes < 60) {
      return `Published ${minutes} mins ago`;
    }
    const hours = Math.floor(minutes / 60);
    return `Published ${hours} ${hours === 1 ? 'hour' : 'hours'} ago`;
  }
}
