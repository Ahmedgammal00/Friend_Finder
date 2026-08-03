import { FormsModule } from '@angular/forms';
import { Component, ElementRef, EventEmitter, Input, Output, ViewChild } from '@angular/core';

import { ComposerAction, ProfileInfo } from '../../core/social.models';

export interface PublishPostEvent {
  caption: string;
  mediaFile?: File;
  mediaType?: 'IMAGE' | 'VIDEO';
}

@Component({
  selector: 'app-post-composer',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './post-composer.component.html'
})
export class PostComposerComponent {
  @Input({ required: true }) profile!: ProfileInfo;
  @Input({ required: true }) composerActions!: ComposerAction[];
  @Input() publishing = false;
  @Output() publish = new EventEmitter<PublishPostEvent>();

  @ViewChild('mediaInput') private mediaInput?: ElementRef<HTMLInputElement>;

  caption = '';
  selectedMedia?: { file: File; type: 'IMAGE' | 'VIDEO' };
  mediaError = '';

  selectMedia(label: string): void {
    if (label !== 'Image' && label !== 'Video') {
      return;
    }

    this.mediaError = '';
    this.selectedMedia = undefined;
    const input = this.mediaInput?.nativeElement;
    if (!input) {
      return;
    }
    input.value = '';
    input.accept = label === 'Video' ? 'video/*' : 'image/*';
    input.click();
  }

  handleMediaSelection(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) {
      return;
    }

    const type = file.type.startsWith('video/') ? 'VIDEO' : file.type.startsWith('image/') ? 'IMAGE' : undefined;
    if (!type) {
      this.mediaError = 'Please choose an image or video file.';
      this.selectedMedia = undefined;
      return;
    }

    this.mediaError = '';
    this.selectedMedia = { file, type };
  }

  removeSelectedMedia(): void {
    this.selectedMedia = undefined;
    this.mediaError = '';
    if (this.mediaInput) {
      this.mediaInput.nativeElement.value = '';
    }
  }

  submit(): void {
    const value = this.caption.trim();
    if (!value || this.publishing) {
      return;
    }
    this.publish.emit({
      caption: value,
      mediaFile: this.selectedMedia?.file,
      mediaType: this.selectedMedia?.type
    });
    this.caption = '';
    this.removeSelectedMedia();
  }
}
