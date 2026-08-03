import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { ApiMediaFile } from '../../core/api/api.models';
import { AuthService } from '../../core/api/auth.service';
import { SocialApiService } from '../../core/api/social-api.service';
import { followItems, menuItems, profile } from '../../core/social-data';
import { LeftSidebarComponent } from '../../layout/left-sidebar/left-sidebar.component';
import { RightRailComponent } from '../../layout/right-rail/right-rail.component';

@Component({
  selector: 'app-media-page',
  standalone: true,
  imports: [LeftSidebarComponent, RightRailComponent],
  templateUrl: './media-page.component.html'
})
export class MediaPageComponent implements OnInit {
  readonly profile = profile;
  readonly followItems = followItems;
  readonly menuItems = menuItems;
  mediaItems: ApiMediaFile[] = [];
  isAuthenticated = false;
  loading = false;
  uploading = false;
  notice = '';
  uploadNotice = '';
  selectedFile: File | null = null;

  @ViewChild('fileInput') private fileInput?: ElementRef<HTMLInputElement>;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly authService: AuthService,
    private readonly socialApi: SocialApiService
  ) {}

  ngOnInit(): void {
    this.isAuthenticated = this.authService.isAuthenticated;
    if (this.isAuthenticated) {
      this.loadMedia();
    }
  }

  get typeLabel(): string {
    return (this.route.snapshot.data['type'] as string | undefined) ?? 'Image';
  }

  get mediaType(): 'IMAGE' | 'VIDEO' {
    return this.typeLabel === 'Video' ? 'VIDEO' : 'IMAGE';
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
    this.uploadNotice = '';
  }

  uploadSelected(): void {
    if (!this.selectedFile || this.uploading) {
      return;
    }
    this.uploading = true;
    this.uploadNotice = '';
    this.socialApi.uploadMedia(this.selectedFile, this.mediaType).subscribe({
      next: media => {
        this.mediaItems = [media, ...this.mediaItems];
        this.selectedFile = null;
        this.uploading = false;
        this.uploadNotice = `${this.typeLabel} uploaded successfully.`;
        if (this.fileInput) {
          this.fileInput.nativeElement.value = '';
        }
      },
      error: error => {
        this.uploading = false;
        this.uploadNotice = error?.error?.message ?? 'The media upload failed.';
      }
    });
  }

  private loadMedia(): void {
    this.loading = true;
    this.socialApi.getMedia(this.mediaType).subscribe({
      next: response => {
        this.mediaItems = response.content;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.notice = 'The media library is unavailable right now.';
      }
    });
  }
}
