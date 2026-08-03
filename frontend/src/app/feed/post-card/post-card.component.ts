import { FormsModule } from '@angular/forms';
import { Component, EventEmitter, Input, OnInit, Output, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ApiComment } from '../../core/api/api.models';
import { SocialApiService } from '../../core/api/social-api.service';
import { FeaturePost } from '../../core/social.models';

@Component({
  selector: 'app-post-card',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './post-card.component.html'
})
export class PostCardComponent implements OnInit {
  @Input({ required: true }) post!: FeaturePost;
  @Output() likePost = new EventEmitter<FeaturePost>();
  @Output() commentPost = new EventEmitter<{ post: FeaturePost; content: string }>();
  @Input() canManage = false;
  @Output() editPost = new EventEmitter<{ post: FeaturePost; caption: string }>();
  @Output() deletePost = new EventEmitter<FeaturePost>();

  commentText = '';
  commentsLoading = false;
  editing = false;
  editText = '';

  private readonly socialApi = inject(SocialApiService);

  ngOnInit(): void {
    if (!this.post.id) {
      return;
    }
    this.commentsLoading = true;
    this.socialApi.getComments(this.post.id, 0, 20).subscribe({
      next: response => {
        this.post.commentsPreview = response.content.map(comment => this.toCommentPreview(comment));
        this.post.commentsCount = response.totalElements;
        this.commentsLoading = false;
      },
      error: () => {
        this.commentsLoading = false;
      }
    });
  }

  submitComment(): void {
    const content = this.commentText.trim();
    if (!content) {
      return;
    }
    this.commentPost.emit({ post: this.post, content });
    this.commentText = '';
  }

  beginEdit(): void {
    this.editText = this.post.content;
    this.editing = true;
  }

  cancelEdit(): void {
    this.editing = false;
    this.editText = '';
  }

  submitEdit(): void {
    const caption = this.editText.trim();
    if (!caption) {
      return;
    }
    this.editPost.emit({ post: this.post, caption });
    this.editing = false;
  }

  requestDelete(): void {
    this.deletePost.emit(this.post);
  }

  private toCommentPreview(comment: ApiComment) {
    const name = comment.authorFullName || comment.authorUsername;
    return {
      authorId: comment.authorId,
      author: name,
      text: comment.content,
      avatar: name.charAt(0).toUpperCase(),
      tone: '#dbeef7'
    };
  }
}
