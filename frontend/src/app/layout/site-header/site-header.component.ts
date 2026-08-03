import { AsyncPipe } from '@angular/common';
import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { Subject, catchError, debounceTime, distinctUntilChanged, map, of, switchMap, timer } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { ApiUserSummary } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { topNavItems } from '../../core/social-data';

@Component({
  selector: 'app-site-header',
  standalone: true,
  imports: [AsyncPipe, FormsModule, RouterLink, RouterLinkActive],
  templateUrl: './site-header.component.html'
})
export class SiteHeaderComponent implements OnInit {
  readonly title = 'Friend Finder';
  readonly topNavItems = topNavItems;
  searchQuery = '';
  searchResults: ApiUserSummary[] = [];
  searchNotice = '';

  private readonly authService = inject(AuthService);
  private readonly socialApi = inject(SocialApiService);
  private readonly searchTerms = new Subject<string>();
  private readonly destroyRef = inject(DestroyRef);
  readonly currentUser$ = this.authService.currentUser$;
  readonly unreadNotifications$ = this.socialApi.unreadNotifications$;
  readonly unreadMessages$ = this.socialApi.unreadMessages$;

  ngOnInit(): void {
    timer(0, 5000).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      if (this.authService.isAuthenticated) {
        this.socialApi.refreshUnreadNotifications();
        this.socialApi.refreshUnreadMessages();
      }
    });
  }

  constructor() {
    this.searchTerms.pipe(
      map(value => value.trim()),
      debounceTime(250),
      distinctUntilChanged(),
      switchMap(query => {
        this.searchNotice = '';
        if (query.length < 1 || !this.authService.isAuthenticated) {
          return of([] as ApiUserSummary[]);
        }
        return this.socialApi.searchUsers(query, 0, 8).pipe(
          map(page => page.content),
          catchError(() => {
            this.searchNotice = 'Search is unavailable right now.';
            return of([] as ApiUserSummary[]);
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(results => {
      this.searchResults = results;
      if (this.searchQuery.trim().length >= 1 && results.length === 0 && !this.searchNotice) {
        this.searchNotice = 'No people found.';
      }
    });
  }

  onSearch(value: string): void {
    this.searchQuery = value;
    this.searchTerms.next(value);
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.searchResults = [];
    this.searchNotice = '';
  }

  signOut(): void {
    this.authService.logout().subscribe({
      next: () => void this.router.navigateByUrl('/login'),
      error: () => void this.router.navigateByUrl('/login')
    });
  }

  private readonly router = inject(Router);
}
