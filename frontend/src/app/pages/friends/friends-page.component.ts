import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ApiFriend, ApiFriendRequest, ApiUserSummary } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { followItems, menuItems, profile as fallbackProfile } from '../../core/social-data';
import { ProfileInfo } from '../../core/social.models';
import { LeftSidebarComponent } from '../../layout/left-sidebar/left-sidebar.component';
import { RightRailComponent } from '../../layout/right-rail/right-rail.component';
import { avatarUrl } from '../../core/avatar';

@Component({
  selector: 'app-friends-page',
  standalone: true,
  imports: [LeftSidebarComponent, RightRailComponent, RouterLink],
  templateUrl: './friends-page.component.html'
})
export class FriendsPageComponent implements OnInit {
  profile: ProfileInfo = { ...fallbackProfile };
  readonly followItems = followItems;
  readonly menuItems = menuItems;
  receivedRequests: ApiFriendRequest[] = [];
  sentRequests: ApiFriendRequest[] = [];
  suggestions: ApiUserSummary[] = [];
  friends: ApiFriend[] = [];
  friendsLoading = false;
  requestNotice = '';
  sendingUserId: number | null = null;
  processingRequestId: number | null = null;

  constructor(
    private readonly authService: AuthService,
    private readonly socialApi: SocialApiService
  ) {}

  ngOnInit(): void {
    if (!this.authService.isAuthenticated) {
      return;
    }

    const currentUser = this.authService.currentUser;
    if (currentUser) {
      this.profile = {
        ...this.profile,
        name: currentUser.fullName,
        avatarUrl: avatarUrl(currentUser.profilePhotoUrl, currentUser.fullName)
      };
    }

    this.friendsLoading = true;
    this.socialApi.getFriends().subscribe({
      next: response => {
        this.friends = response.content;
        this.friendsLoading = false;
      },
      error: () => {
        this.friendsLoading = false;
        this.requestNotice = 'Your friends list is unavailable right now.';
      }
    });

    this.socialApi.getReceivedFriendRequests().subscribe({
      next: response => this.receivedRequests = response.content,
      error: () => this.requestNotice = 'Friend requests are unavailable right now.'
    });
    this.socialApi.getSentFriendRequests().subscribe({
      next: response => this.sentRequests = response.content,
      error: () => this.requestNotice = 'Sent requests are unavailable right now.'
    });
    this.socialApi.getFriendSuggestions().subscribe({
      next: response => this.suggestions = response.content,
      error: () => this.requestNotice = 'Suggestions are unavailable right now.'
    });
  }

  sendRequest(suggestion: ApiUserSummary): void {
    if (this.sendingUserId !== null) {
      return;
    }

    this.requestNotice = '';
    this.sendingUserId = suggestion.id;
    this.socialApi.sendFriendRequest(suggestion.id).subscribe({
      next: request => {
        this.suggestions = this.suggestions.filter(item => item.id !== suggestion.id);
        this.sentRequests = [request, ...this.sentRequests];
        this.sendingUserId = null;
      },
      error: error => {
        this.sendingUserId = null;
        this.requestNotice = error?.error?.message ?? 'The friend request could not be sent.';
      }
    });
  }

  acceptRequest(request: ApiFriendRequest): void {
    if (this.processingRequestId !== null) {
      return;
    }

    this.requestNotice = '';
    this.processingRequestId = request.id;
    this.socialApi.acceptFriendRequest(request.id).subscribe({
      next: () => {
        this.receivedRequests = this.receivedRequests.filter(item => item.id !== request.id);
        this.processingRequestId = null;
      },
      error: error => {
        this.processingRequestId = null;
        this.requestNotice = error?.error?.message ?? 'The friend request could not be accepted.';
      }
    });
  }

  rejectRequest(request: ApiFriendRequest): void {
    if (this.processingRequestId !== null) {
      return;
    }

    this.requestNotice = '';
    this.processingRequestId = request.id;
    this.socialApi.rejectFriendRequest(request.id).subscribe({
      next: () => {
        this.receivedRequests = this.receivedRequests.filter(item => item.id !== request.id);
        this.processingRequestId = null;
      },
      error: error => {
        this.processingRequestId = null;
        this.requestNotice = error?.error?.message ?? 'The friend request could not be rejected.';
      }
    });
  }

  friendInitial(friend: ApiFriend): string {
    return (friend.friend.fullName || friend.friend.username).charAt(0).toUpperCase();
  }
}
