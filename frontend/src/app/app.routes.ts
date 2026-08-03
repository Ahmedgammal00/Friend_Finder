import { Routes } from '@angular/router';

import { AuthPageComponent } from './pages/auth/auth-page.component';
import { authGuard } from './core/api/auth.guard';
import { FriendsPageComponent } from './pages/friends/friends-page.component';
import { HomePageComponent } from './pages/home/home-page.component';
import { MediaPageComponent } from './pages/media/media-page.component';
import { NotificationsPageComponent } from './pages/notifications/notifications-page.component';
import { MessagesPageComponent } from './pages/messages/messages-page.component';
import { ProfilePageComponent } from './pages/profile/profile-page.component';

export const routes: Routes = [
  { path: '', component: HomePageComponent, title: 'Friend Finder', canActivate: [authGuard] },
  { path: 'profile/:id', component: ProfilePageComponent, title: 'Profile - Friend Finder', canActivate: [authGuard] },
  { path: 'profile', component: ProfilePageComponent, title: 'Profile - Friend Finder', canActivate: [authGuard] },
  { path: 'friends', component: FriendsPageComponent, title: 'Friends - Friend Finder', canActivate: [authGuard] },
  { path: 'images', component: MediaPageComponent, title: 'Images - Friend Finder', data: { type: 'Image' }, canActivate: [authGuard] },
  { path: 'videos', component: MediaPageComponent, title: 'Videos - Friend Finder', data: { type: 'Video' }, canActivate: [authGuard] },
  { path: 'notifications', component: NotificationsPageComponent, title: 'Notifications - Friend Finder', canActivate: [authGuard] },
  { path: 'messages', component: MessagesPageComponent, title: 'Messages - Friend Finder', canActivate: [authGuard] },
  { path: 'messages/:id', component: MessagesPageComponent, title: 'Messages - Friend Finder', canActivate: [authGuard] },
  { path: 'login', component: AuthPageComponent, title: 'Login - Friend Finder', data: { mode: 'login' } },
  { path: 'register', component: AuthPageComponent, title: 'Register - Friend Finder', data: { mode: 'register' } },
  { path: 'forgot-password', component: AuthPageComponent, title: 'Forgot Password - Friend Finder', data: { mode: 'forgot' } },
  { path: 'reset-password', component: AuthPageComponent, title: 'Reset Password - Friend Finder', data: { mode: 'reset' } },
  { path: 'timeline', redirectTo: '', pathMatch: 'full' },
  { path: 'contact', redirectTo: 'messages', pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];
