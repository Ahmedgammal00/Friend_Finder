import { Component, ViewEncapsulation } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';

import { SiteHeaderComponent } from './layout/site-header/site-header.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, SiteHeaderComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
  encapsulation: ViewEncapsulation.None
})
export class AppComponent {
  readonly title = 'Friend Finder';
  showHeader = false;

  constructor(private readonly router: Router) {
    this.updateHeaderVisibility(this.router.url);
    this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(event => this.updateHeaderVisibility(event.urlAfterRedirects));
  }

  private updateHeaderVisibility(url: string): void {
    const path = url.split('?')[0];
    const isAuthPage = ['/login', '/register', '/forgot-password', '/reset-password'].includes(path);
    this.showHeader = !isAuthPage;
  }
}
