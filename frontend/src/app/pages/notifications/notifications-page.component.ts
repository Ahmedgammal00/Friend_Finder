import { Component, OnInit } from '@angular/core';

import { ApiNotification } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { activityItems, followItems, menuItems, profile as fallbackProfile } from '../../core/social-data';
import { ProfileInfo } from '../../core/social.models';
import { LeftSidebarComponent } from '../../layout/left-sidebar/left-sidebar.component';
import { RightRailComponent } from '../../layout/right-rail/right-rail.component';
import { avatarUrl } from '../../core/avatar';

@Component({
  selector: 'app-notifications-page',
  standalone: true,
  imports: [LeftSidebarComponent, RightRailComponent],
  templateUrl: './notifications-page.component.html'
})
export class NotificationsPageComponent implements OnInit {
  profile: ProfileInfo = { ...fallbackProfile };
  readonly menuItems = menuItems;
  readonly followItems = followItems;
  readonly activityItems = activityItems;
  notifications: ApiNotification[] = [];
  loading = false;
  notice = '';
  markingAll = false;

  constructor(
    private readonly authService: AuthService,
    private readonly socialApi: SocialApiService
  ) {}

  ngOnInit(): void {
    const user = this.authService.currentUser;
    if (user) {
      this.profile = {
        ...this.profile,
        name: user.fullName,
        avatarUrl: avatarUrl(user.profilePhotoUrl, user.fullName)
      };
    }
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.loading = true;
    this.socialApi.getNotifications().subscribe({
      next: response => {
        this.notifications = response.content;
        this.loading = false;
        this.socialApi.refreshUnreadNotifications();
      },
      error: () => {
        this.loading = false;
        this.notice = 'Notifications are unavailable right now.';
      }
    });
  }

  markRead(notification: ApiNotification): void {
    if (notification.read) {
      return;
    }
    this.socialApi.markNotificationRead(notification.id).subscribe({
      next: updated => {
        notification.read = updated.read;
        this.socialApi.refreshUnreadNotifications();
      },
      error: () => {
        this.notice = 'This notification could not be updated.';
      }
    });
  }

  markAllRead(): void {
    if (this.markingAll || !this.notifications.some(notification => !notification.read)) {
      return;
    }
    this.markingAll = true;
    this.socialApi.markAllNotificationsRead().subscribe({
      next: () => {
        this.notifications = this.notifications.map(notification => ({ ...notification, read: true }));
        this.markingAll = false;
      },
      error: () => {
        this.markingAll = false;
        this.notice = 'Notifications could not be marked as read.';
      }
    });
  }

  relativeTime(createdAt?: string | null): string {
    if (!createdAt) {
      return 'Just now';
    }
    const minutes = Math.max(0, Math.floor((Date.now() - new Date(createdAt).getTime()) / 60_000));
    if (minutes < 1) {
      return 'Just now';
    }
    if (minutes < 60) {
      return `${minutes} min${minutes === 1 ? '' : 's'} ago`;
    }
    const hours = Math.floor(minutes / 60);
    return `${hours} hour${hours === 1 ? '' : 's'} ago`;
  }
}
