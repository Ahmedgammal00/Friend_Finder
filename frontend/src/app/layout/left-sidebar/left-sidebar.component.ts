import { Component, Input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { FollowItem, MenuItem, ProfileInfo } from '../../core/social.models';

@Component({
  selector: 'app-left-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './left-sidebar.component.html'
})
export class LeftSidebarComponent {
  @Input({ required: true }) profile!: ProfileInfo;
  @Input({ required: true }) menuItems!: MenuItem[];
  @Input({ required: true }) followItems!: FollowItem[];

  get quickFriends(): FollowItem[] {
    return this.followItems.slice(0, 9);
  }
}
