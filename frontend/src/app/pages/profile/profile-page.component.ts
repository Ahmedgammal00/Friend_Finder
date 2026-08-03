import { Component, ElementRef, ViewChild, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Observable, catchError, forkJoin, of, switchMap } from 'rxjs';

import { ApiComment, ApiFriend, ApiFriendConnectionStatus, ApiMediaFile, ApiPage, ApiPost, ApiUser, FriendConnectionStatus, UpdateProfileRequest } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { profile } from '../../core/social-data';
import { avatarUrl } from '../../core/avatar';

@Component({
  selector: 'app-profile-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './profile-page.component.html'
})
export class ProfilePageComponent {
  readonly profile = profile;
  selectedUser: ApiUser | null = null;
  profilePosts: ApiPost[] = [];
  profileImages: ApiMediaFile[] = [];
  profileVideos: ApiMediaFile[] = [];
  profileFriends: ApiFriend[] = [];
  profilePostTotal = 0;
  profileFriendTotal = 0;
  profileMediaTotal = 0;
  activeTab: 'posts' | 'about' | 'photos' | 'friends' = 'posts';
  loading = false;
  contentLoading = false;
  notice = '';
  requestSent = false;
  friendStatus: FriendConnectionStatus = 'NONE';
  requestId: number | null = null;
  statusLoading = false;
  requestLoading = false;
  editMode = false;
  savingProfile = false;
  editFullName = '';
  editAbout = '';
  selectedProfileFile: File | null = null;
  selectedCoverFile: File | null = null;
  editingPostId: number | null = null;
  editingCaption = '';
  postActionId: number | null = null;
  profileComments: Record<number, ApiComment[]> = {};
  profileCommentText: Record<number, string> = {};
  profileCommentsLoading: Record<number, boolean> = {};
  profileCommentSaving: Record<number, boolean> = {};
  profileLikeLoadingId: number | null = null;

  @ViewChild('profileFileInput') private profileFileInput?: ElementRef<HTMLInputElement>;
  @ViewChild('coverFileInput') private coverFileInput?: ElementRef<HTMLInputElement>;

  private readonly route = inject(ActivatedRoute);
  private readonly authService = inject(AuthService);
  private readonly socialApi = inject(SocialApiService);

  constructor() {
    const userId = Number(this.route.snapshot.paramMap.get('id'));
    if (Number.isInteger(userId) && userId > 0) {
      this.loading = true;
      this.socialApi.getUser(userId).subscribe({
        next: user => {
          this.selectedUser = user;
          this.loading = false;
          this.loadConnectionStatus(user.id);
          this.loadProfileContent(user.id);
        },
        error: () => {
          this.notice = 'This profile is unavailable right now.';
          this.loading = false;
        }
      });
      return;
    }

    const currentUser = this.authService.currentUser;
    if (currentUser) {
      this.selectedUser = currentUser;
      this.loadProfileContent(currentUser.id);
    }
  }

  get isCurrentUser(): boolean {
    return this.selectedUser?.id === this.authService.currentUser?.id;
  }

  get mediaCount(): number {
    return this.profileImages.length + this.profileVideos.length;
  }

  avatarUrl(photoUrl: string | null | undefined, name: string | null | undefined): string {
    return avatarUrl(photoUrl, name);
  }

  selectTab(tab: 'posts' | 'about' | 'photos' | 'friends'): void {
    this.activeTab = tab;
  }

  beginPostEdit(post: ApiPost): void {
    if (!this.isCurrentUser || !post.id) {
      return;
    }
    this.editingPostId = post.id;
    this.editingCaption = post.caption;
    this.notice = '';
  }

  cancelPostEdit(): void {
    this.editingPostId = null;
    this.editingCaption = '';
  }

  savePostEdit(post: ApiPost): void {
    const caption = this.editingCaption.trim();
    if (!this.isCurrentUser || !post.id || !caption || this.postActionId !== null) {
      return;
    }

    this.postActionId = post.id;
    this.socialApi.updatePost(post.id, caption).subscribe({
      next: updated => {
        this.profilePosts = this.profilePosts.map(item => item.id === updated.id ? updated : item);
        this.postActionId = null;
        this.cancelPostEdit();
        this.notice = 'Post updated successfully.';
      },
      error: error => {
        this.postActionId = null;
        this.notice = error?.error?.message ?? 'The post could not be updated.';
      }
    });
  }

  deleteProfilePost(post: ApiPost): void {
    if (!this.isCurrentUser || !post.id || this.postActionId !== null) {
      return;
    }
    if (!window.confirm('Delete this post?')) {
      return;
    }

    this.postActionId = post.id;
    this.socialApi.deletePost(post.id).subscribe({
      next: () => {
        this.postActionId = null;
        this.cancelPostEdit();
        this.notice = 'Post deleted successfully.';
        this.loadProfileContent(this.selectedUser?.id ?? 0);
      },
      error: error => {
        this.postActionId = null;
        this.notice = error?.error?.message ?? 'The post could not be deleted.';
      }
    });
  }

  toggleProfileLike(post: ApiPost): void {
    if (!post.id || !this.authService.isAuthenticated || this.profileLikeLoadingId !== null) {
      return;
    }

    this.profileLikeLoadingId = post.id;
    const request$ = post.likedByCurrentUser
      ? this.socialApi.unlikePost(post.id)
      : this.socialApi.likePost(post.id);

    request$.subscribe({
      next: response => {
        post.likesCount = response.likesCount;
        post.likedByCurrentUser = response.likedByCurrentUser;
        this.profileLikeLoadingId = null;
      },
      error: error => {
        this.profileLikeLoadingId = null;
        this.notice = error?.error?.message ?? 'The reaction could not be updated.';
      }
    });
  }

  addProfileComment(post: ApiPost): void {
    if (!post.id || !this.authService.isAuthenticated || this.profileCommentSaving[post.id]) {
      return;
    }

    const content = (this.profileCommentText[post.id] ?? '').trim();
    if (!content) {
      return;
    }

    this.profileCommentSaving[post.id] = true;
    this.socialApi.addComment(post.id, content).subscribe({
      next: comment => {
        this.profileComments[post.id!] = [
          ...(this.profileComments[post.id!] ?? []),
          comment
        ];
        post.commentsCount += 1;
        this.profileCommentText[post.id!] = '';
        this.profileCommentSaving[post.id!] = false;
      },
      error: error => {
        this.profileCommentSaving[post.id!] = false;
        this.notice = error?.error?.message ?? 'The comment could not be added.';
      }
    });
  }

  addFriend(): void {
    if (!this.selectedUser || this.isCurrentUser || !this.authService.isAuthenticated) {
      return;
    }
    this.requestLoading = true;
    this.notice = '';
    this.socialApi.sendFriendRequest(this.selectedUser.id).subscribe({
      next: request => {
        this.requestSent = true;
        this.requestId = request.id;
        this.friendStatus = 'PENDING_SENT';
        this.requestLoading = false;
        this.notice = 'Friend request sent.';
      },
      error: error => {
        this.requestLoading = false;
        this.notice = error?.error?.message ?? 'This friend request could not be sent.';
      }
    });
  }

  beginEdit(): void {
    if (!this.selectedUser || !this.isCurrentUser) {
      return;
    }
    this.editFullName = this.selectedUser.fullName;
    this.editAbout = this.selectedUser.about ?? '';
    this.selectedProfileFile = null;
    this.selectedCoverFile = null;
    this.editMode = true;
  }

  cancelEdit(): void {
    this.editMode = false;
    this.selectedProfileFile = null;
    this.selectedCoverFile = null;
    if (this.profileFileInput) {
      this.profileFileInput.nativeElement.value = '';
    }
    if (this.coverFileInput) {
      this.coverFileInput.nativeElement.value = '';
    }
  }

  selectProfileFile(event: Event): void {
    this.selectedProfileFile = (event.target as HTMLInputElement).files?.[0] ?? null;
  }

  selectCoverFile(event: Event): void {
    this.selectedCoverFile = (event.target as HTMLInputElement).files?.[0] ?? null;
  }

  saveProfile(): void {
    if (!this.selectedUser || !this.isCurrentUser) {
      this.notice = 'Open your own profile to edit it.';
      return;
    }
    if (this.savingProfile) {
      return;
    }
    if (!this.editFullName.trim()) {
      this.notice = 'Full name is required.';
      return;
    }

    this.savingProfile = true;
    this.notice = '';
    const uploads: Observable<ApiMediaFile | null>[] = [];
    if (this.selectedProfileFile) {
      uploads.push(this.socialApi.uploadMedia(this.selectedProfileFile, 'IMAGE', 'PROFILE_PHOTO'));
    }
    if (this.selectedCoverFile) {
      uploads.push(this.socialApi.uploadMedia(this.selectedCoverFile, 'IMAGE', 'COVER_PHOTO'));
    }

    (uploads.length > 0 ? forkJoin(uploads) : of([] as (ApiMediaFile | null)[])).pipe(
      switchMap(media => {
        const request: UpdateProfileRequest = {
          fullName: this.editFullName.trim(),
          about: this.editAbout.trim()
        };
        let mediaIndex = 0;
        if (this.selectedProfileFile) {
          request.profilePhotoUrl = media[mediaIndex++]?.url;
        }
        if (this.selectedCoverFile) {
          request.coverPhotoUrl = media[mediaIndex]?.url;
        }
        return this.authService.updateCurrentUser(request);
      })
    ).subscribe({
      next: user => {
        this.selectedUser = user;
        this.savingProfile = false;
        this.editMode = false;
        this.selectedProfileFile = null;
        this.selectedCoverFile = null;
        this.notice = 'Profile updated successfully.';
        this.loadProfileContent(user.id);
      },
      error: error => {
        this.savingProfile = false;
        this.notice = error?.error?.message ?? 'The profile could not be updated.';
      }
    });
  }

  acceptRequest(): void {
    if (!this.requestId || this.requestLoading) {
      return;
    }

    this.requestLoading = true;
    this.socialApi.acceptFriendRequest(this.requestId).subscribe({
      next: () => {
        this.friendStatus = 'FRIENDS';
        this.requestLoading = false;
        this.notice = 'You are now friends.';
      },
      error: error => {
        this.requestLoading = false;
        this.notice = error?.error?.message ?? 'The friend request could not be accepted.';
      }
    });
  }

  rejectRequest(): void {
    if (!this.requestId || this.requestLoading) {
      return;
    }

    this.requestLoading = true;
    this.socialApi.rejectFriendRequest(this.requestId).subscribe({
      next: () => {
        this.friendStatus = 'NONE';
        this.requestId = null;
        this.requestLoading = false;
        this.notice = 'Friend request rejected.';
      },
      error: error => {
        this.requestLoading = false;
        this.notice = error?.error?.message ?? 'The friend request could not be rejected.';
      }
    });
  }

  private loadConnectionStatus(userId: number): void {
    this.statusLoading = true;
    this.socialApi.getFriendConnectionStatus(userId).subscribe({
      next: (status: ApiFriendConnectionStatus) => {
        this.friendStatus = status.status;
        this.requestId = status.requestId ?? null;
        this.requestSent = status.status === 'PENDING_SENT';
        this.statusLoading = false;
      },
      error: () => {
        this.statusLoading = false;
        this.notice = 'The connection status is unavailable right now.';
      }
    });
  }

  private loadProfileContent(userId: number): void {
    this.contentLoading = true;
    this.profilePostTotal = 0;
    this.profileFriendTotal = 0;
    this.profileMediaTotal = 0;
    const emptyPage = <T>(): ApiPage<T> => ({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 0,
      numberOfElements: 0,
      first: true,
      last: true
    });
    const safePage = <T>(request: Observable<ApiPage<T>>): Observable<ApiPage<T>> => request.pipe(
      catchError(() => {
        this.notice = 'Some profile content is unavailable right now.';
        return of(emptyPage<T>());
      })
    );

    forkJoin({
      posts: safePage(this.socialApi.getUserPosts(userId, 0, 10)),
      friends: safePage(this.socialApi.getUserFriends(userId, 0, 50))
    }).subscribe({
      next: response => {
        this.profilePosts = response.posts.content;
        this.profileComments = {};
        this.profileCommentText = {};
        this.profileCommentsLoading = {};
        this.profileCommentSaving = {};
        response.posts.content.forEach(post => {
          if (post.id) {
            this.loadProfileComments(post.id);
          }
        });
        const postMedia = response.posts.content
          .flatMap(post => post.media ?? [])
          .filter((media, index, mediaItems) => mediaItems.findIndex(item => item.id === media.id) === index);
        this.profileImages = postMedia.filter(media => media.mediaType === 'IMAGE');
        this.profileVideos = postMedia.filter(media => media.mediaType === 'VIDEO');
        this.profileFriends = response.friends.content;
        this.profilePostTotal = response.posts.totalElements;
        this.profileFriendTotal = response.friends.totalElements;
        this.profileMediaTotal = postMedia.length;
        this.contentLoading = false;
      },
      error: () => {
        this.contentLoading = false;
        this.notice = 'Some profile content is unavailable right now.';
      }
    });
  }

  private loadProfileComments(postId: number): void {
    this.profileCommentsLoading[postId] = true;
    this.socialApi.getComments(postId, 0, 20).subscribe({
      next: response => {
        this.profileComments[postId] = response.content;
        this.profileCommentsLoading[postId] = false;
      },
      error: () => {
        this.profileCommentsLoading[postId] = false;
      }
    });
  }
}
