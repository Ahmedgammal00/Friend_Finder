import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { ApiFriend, ApiMessage, ApiUser } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { avatarUrl } from '../../core/avatar';

@Component({
  selector: 'app-messages-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './messages-page.component.html'
})
export class MessagesPageComponent implements OnInit {
  otherUser: ApiUser | null = null;
  messages: ApiMessage[] = [];
  friends: ApiFriend[] = [];
  draft = '';
  loading = false;
  sending = false;
  notice = '';

  private otherUserId = 0;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly authService: AuthService,
    private readonly socialApi: SocialApiService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) {
      this.loadFriends();
      return;
    }
    this.otherUserId = Number(idParam);
    if (!Number.isInteger(this.otherUserId) || this.otherUserId <= 0) {
      this.notice = 'This conversation is unavailable right now.';
      return;
    }
    this.loading = true;
    this.socialApi.getUser(this.otherUserId).subscribe({
      next: user => {
        this.otherUser = user;
        this.loadThread();
      },
      error: () => {
        this.loading = false;
        this.notice = 'This profile is unavailable right now.';
      }
    });
  }

  loadThread(): void {
    this.socialApi.getMessageThread(this.otherUserId).subscribe({
      next: response => {
        this.messages = response.content;
        this.loading = false;
        this.socialApi.refreshUnreadMessages();
      },
      error: error => {
        this.loading = false;
        this.notice = error?.error?.message ?? 'Messages are available for accepted friends only.';
      }
    });
  }

  private loadFriends(): void {
    this.loading = true;
    this.socialApi.getFriends(0, 50).subscribe({
      next: response => {
        this.friends = response.content;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.notice = 'Your messages are unavailable right now.';
      }
    });
  }

  send(): void {
    const content = this.draft.trim();
    if (!content || this.sending || !this.otherUserId) {
      return;
    }
    this.sending = true;
    this.socialApi.sendMessage(this.otherUserId, content).subscribe({
      next: message => {
        this.messages = [...this.messages, message];
        this.draft = '';
        this.sending = false;
      },
      error: error => {
        this.sending = false;
        this.notice = error?.error?.message ?? 'The message could not be sent.';
      }
    });
  }

  isMine(message: ApiMessage): boolean {
    return message.senderId === this.authService.currentUser?.id;
  }

  avatarUrl(photoUrl: string | null | undefined, name: string | null | undefined): string {
    return avatarUrl(photoUrl, name);
  }

  relativeTime(createdAt?: string | null): string {
    if (!createdAt) {
      return 'Just now';
    }
    const minutes = Math.max(0, Math.floor((Date.now() - new Date(createdAt).getTime()) / 60_000));
    return minutes < 1 ? 'Just now' : `${minutes} min${minutes === 1 ? '' : 's'} ago`;
  }
}
