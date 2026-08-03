import { Component, Input, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ApiUserSummary } from '../../core/api/api.models';
import { SocialApiService } from '../../core/api/social-api.service';
import { avatarUrl } from '../../core/avatar';
import { ActivityItem, FollowItem } from '../../core/social.models';

@Component({
  selector: 'app-right-rail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './right-rail.component.html'
})
export class RightRailComponent implements OnInit {
  @Input({ required: true }) followItems!: FollowItem[];
  @Input({ required: true }) activityItems!: ActivityItem[];

  suggestions: ApiUserSummary[] = [];
  loading = false;
  sendingUserId: number | null = null;
  notice = '';

  constructor(private readonly socialApi: SocialApiService) {}

  ngOnInit(): void {
    this.loadSuggestions();
  }

  avatarUrl(photoUrl: string | null | undefined, name: string): string {
    return avatarUrl(photoUrl, name);
  }

  sendRequest(person: ApiUserSummary): void {
    if (this.sendingUserId !== null) {
      return;
    }

    this.sendingUserId = person.id;
    this.notice = '';
    this.socialApi.sendFriendRequest(person.id).subscribe({
      next: () => {
        this.suggestions = this.suggestions.filter(item => item.id !== person.id);
        this.sendingUserId = null;
      },
      error: error => {
        this.sendingUserId = null;
        this.notice = error?.error?.message ?? 'The friend request could not be sent.';
      }
    });
  }

  private loadSuggestions(): void {
    this.loading = true;
    this.socialApi.getFriendSuggestions(0, 10).subscribe({
      next: response => {
        this.suggestions = response.content;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.notice = 'Suggestions are unavailable right now.';
      }
    });
  }
}
