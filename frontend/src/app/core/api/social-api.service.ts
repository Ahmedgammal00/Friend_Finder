import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, map } from 'rxjs';

import { API_BASE_URL } from './api.config';
import { API_ORIGIN } from './api.config';
import {
  ApiComment,
  ApiFriendRequest,
  ApiFriendConnectionStatus,
  ApiFriend,
  ApiMediaFile,
  ApiMessage,
  ApiNotification,
  ApiPage,
  ApiPost,
  ApiUserSummary,
  ApiUser,
  UpdatePostRequest,
  PostLikeResponse
} from './api.models';

@Injectable({ providedIn: 'root' })
export class SocialApiService {
  private readonly http = inject(HttpClient);
  private readonly unreadNotificationsSubject = new BehaviorSubject<number>(0);
  private readonly unreadMessagesSubject = new BehaviorSubject<number>(0);
  readonly unreadNotifications$ = this.unreadNotificationsSubject.asObservable();
  readonly unreadMessages$ = this.unreadMessagesSubject.asObservable();

  refreshUnreadNotifications(): void {
    this.http.get<number>(`${API_BASE_URL}/notifications/unread-count`).subscribe({
      next: count => this.unreadNotificationsSubject.next(count),
      error: () => this.unreadNotificationsSubject.next(0)
    });
  }

  refreshUnreadMessages(): void {
    this.http.get<number>(`${API_BASE_URL}/messages/unread-count`).subscribe({
      next: count => this.unreadMessagesSubject.next(count),
      error: () => this.unreadMessagesSubject.next(0)
    });
  }

  getFeed(page = 0, size = 10): Observable<ApiPage<ApiPost>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiPost>>(`${API_BASE_URL}/posts/feed`, { params }).pipe(
      map(response => ({
        ...response,
        content: response.content.map(post => this.withMediaUrls(post))
      }))
    );
  }

  getUserPosts(userId: number, page = 0, size = 10): Observable<ApiPage<ApiPost>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiPost>>(`${API_BASE_URL}/posts/user/${userId}`, { params }).pipe(
      map(response => ({
        ...response,
        content: response.content.map(post => this.withMediaUrls(post))
      }))
    );
  }

  createPost(caption: string, mediaIds: number[] = []): Observable<ApiPost> {
    return this.http.post<ApiPost>(`${API_BASE_URL}/posts`, { caption, mediaIds }).pipe(
      map(post => this.withMediaUrls(post))
    );
  }

  updatePost(postId: number, caption: string): Observable<ApiPost> {
    const request: UpdatePostRequest = { caption };
    return this.http.patch<ApiPost>(`${API_BASE_URL}/posts/${postId}`, request).pipe(
      map(post => this.withMediaUrls(post))
    );
  }

  deletePost(postId: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/posts/${postId}`);
  }

  likePost(postId: number): Observable<PostLikeResponse> {
    return this.http.post<PostLikeResponse>(`${API_BASE_URL}/posts/${postId}/like`, {});
  }

  unlikePost(postId: number): Observable<PostLikeResponse> {
    return this.http.delete<PostLikeResponse>(`${API_BASE_URL}/posts/${postId}/like`);
  }

  getComments(postId: number, page = 0, size = 20): Observable<ApiPage<ApiComment>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiComment>>(`${API_BASE_URL}/posts/${postId}/comments`, { params });
  }

  addComment(postId: number, content: string): Observable<ApiComment> {
    return this.http.post<ApiComment>(`${API_BASE_URL}/posts/${postId}/comments`, { content });
  }

  getFriendSuggestions(page = 0, size = 10): Observable<ApiPage<ApiUserSummary>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiUserSummary>>(`${API_BASE_URL}/users/suggestions`, { params });
  }

  getFriends(page = 0, size = 20): Observable<ApiPage<ApiFriend>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiFriend>>(`${API_BASE_URL}/friends`, { params });
  }

  getUserFriends(userId: number, page = 0, size = 20): Observable<ApiPage<ApiFriend>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiFriend>>(`${API_BASE_URL}/friends/user/${userId}`, { params });
  }

  searchUsers(query: string, page = 0, size = 10): Observable<ApiPage<ApiUserSummary>> {
    const params = new HttpParams()
      .set('q', query)
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiUserSummary>>(`${API_BASE_URL}/users/search`, { params });
  }

  getUser(userId: number): Observable<ApiUser> {
    return this.http.get<ApiUser>(`${API_BASE_URL}/users/${userId}`);
  }

  getMedia(type: 'IMAGE' | 'VIDEO', page = 0, size = 12): Observable<ApiPage<ApiMediaFile>> {
    const params = new HttpParams()
      .set('type', type)
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiMediaFile>>(`${API_BASE_URL}/media`, { params }).pipe(
      map(response => ({
        ...response,
        content: response.content.map(media => ({
          ...media,
          url: this.toMediaUrl(media.url)
        }))
      }))
    );
  }

  uploadMedia(file: File, type: 'IMAGE' | 'VIDEO', usageType: 'POST' | 'PROFILE_PHOTO' | 'COVER_PHOTO' = 'POST'): Observable<ApiMediaFile> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('type', type);
    formData.append('usageType', usageType);
    return this.http.post<ApiMediaFile>(`${API_BASE_URL}/media`, formData).pipe(
      map(media => ({ ...media, url: this.toMediaUrl(media.url) }))
    );
  }

  sendFriendRequest(receiverId: number): Observable<ApiFriendRequest> {
    return this.http.post<ApiFriendRequest>(`${API_BASE_URL}/friend-requests`, { receiverId });
  }

  getReceivedFriendRequests(page = 0, size = 20): Observable<ApiPage<ApiFriendRequest>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiFriendRequest>>(`${API_BASE_URL}/friend-requests/received`, { params });
  }

  getSentFriendRequests(page = 0, size = 20): Observable<ApiPage<ApiFriendRequest>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiFriendRequest>>(`${API_BASE_URL}/friend-requests/sent`, { params });
  }

  getFriendConnectionStatus(userId: number): Observable<ApiFriendConnectionStatus> {
    return this.http.get<ApiFriendConnectionStatus>(`${API_BASE_URL}/friend-requests/status/${userId}`);
  }

  acceptFriendRequest(requestId: number): Observable<ApiFriendRequest> {
    return this.http.post<ApiFriendRequest>(`${API_BASE_URL}/friend-requests/${requestId}/accept`, {});
  }

  rejectFriendRequest(requestId: number): Observable<ApiFriendRequest> {
    return this.http.post<ApiFriendRequest>(`${API_BASE_URL}/friend-requests/${requestId}/reject`, {});
  }

  getNotifications(unreadOnly = false, page = 0, size = 30): Observable<ApiPage<ApiNotification>> {
    const params = new HttpParams()
      .set('unreadOnly', unreadOnly)
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiNotification>>(`${API_BASE_URL}/notifications`, { params });
  }

  markNotificationRead(notificationId: number): Observable<ApiNotification> {
    return this.http.post<ApiNotification>(`${API_BASE_URL}/notifications/${notificationId}/read`, {});
  }

  markAllNotificationsRead(): Observable<void> {
    return this.http.post<void>(`${API_BASE_URL}/notifications/read-all`, {}).pipe(
      map(() => {
        this.unreadNotificationsSubject.next(0);
      })
    );
  }

  getMessageThread(userId: number, page = 0, size = 50): Observable<ApiPage<ApiMessage>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiPage<ApiMessage>>(`${API_BASE_URL}/messages/thread/${userId}`, { params });
  }

  sendMessage(userId: number, content: string): Observable<ApiMessage> {
    return this.http.post<ApiMessage>(`${API_BASE_URL}/messages/${userId}`, { content });
  }

  private toMediaUrl(url: string): string {
    return url.startsWith('http') ? url : `${API_ORIGIN}${url}`;
  }

  private withMediaUrls(post: ApiPost): ApiPost {
    return {
      ...post,
      media: (post.media ?? []).map(media => ({
        ...media,
        url: this.toMediaUrl(media.url)
      }))
    };
  }
}
