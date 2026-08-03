export interface ApiUser {
  id: number;
  username: string;
  email: string;
  fullName: string;
  about?: string | null;
  profilePhotoUrl?: string | null;
  coverPhotoUrl?: string | null;
  joinedAt?: string | null;
}

export interface ApiUserSummary {
  id: number;
  username: string;
  fullName: string;
  profilePhotoUrl?: string | null;
}

export interface UpdateProfileRequest {
  fullName?: string;
  about?: string;
  profilePhotoUrl?: string;
  coverPhotoUrl?: string;
}

export interface UpdatePostRequest {
  caption: string;
}

export interface AuthResponse {
  token: string;
  user: ApiUser;
}

export interface LoginRequest {
  identifier: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  fullName: string;
}

export interface ForgotPasswordRequest {
  email: string;
}

export interface ResetPasswordRequest {
  token: string;
  password: string;
}

export interface PasswordResetResponse {
  message: string;
}

export interface ApiPost {
  id: number;
  authorId: number;
  authorUsername: string;
  authorFullName: string;
  authorProfilePhotoUrl?: string | null;
  caption: string;
  createdAt?: string | null;
  likesCount: number;
  commentsCount: number;
  likedByCurrentUser: boolean;
  media?: ApiMediaFile[];
}

export interface ApiPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  numberOfElements: number;
  first: boolean;
  last: boolean;
}

export interface PostLikeResponse {
  postId: number;
  likesCount: number;
  likedByCurrentUser: boolean;
}

export interface ApiComment {
  id: number;
  postId: number;
  authorId: number;
  authorUsername: string;
  authorFullName: string;
  authorProfilePhotoUrl?: string | null;
  content: string;
  createdAt?: string | null;
}

export interface ApiFriendRequest {
  id: number;
  sender: ApiUserSummary;
  receiver: ApiUserSummary;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'CANCELLED';
  createdAt?: string | null;
  respondedAt?: string | null;
}

export interface ApiFriend {
  friend: ApiUserSummary;
  connectedAt?: string | null;
}

export type FriendConnectionStatus = 'NONE' | 'PENDING_SENT' | 'PENDING_RECEIVED' | 'FRIENDS';

export interface ApiFriendConnectionStatus {
  status: FriendConnectionStatus;
  requestId?: number | null;
}

export interface ApiMediaFile {
  id: number;
  ownerId: number;
  ownerUsername: string;
  mediaType: 'IMAGE' | 'VIDEO';
  usageType: 'POST' | 'PROFILE_PHOTO' | 'COVER_PHOTO';
  originalFilename?: string | null;
  contentType?: string | null;
  fileSizeBytes?: number | null;
  url: string;
  createdAt?: string | null;
}

export interface ApiNotification {
  id: number;
  actorId?: number | null;
  actorUsername?: string | null;
  actorFullName?: string | null;
  actorProfilePhotoUrl?: string | null;
  type: 'POST_LIKE' | 'POST_COMMENT' | 'FRIEND_REQUEST' | 'FRIEND_ACCEPTED';
  entityType?: string | null;
  entityId?: number | null;
  message: string;
  read: boolean;
  createdAt?: string | null;
}

export interface ApiMessage {
  id: number;
  senderId: number;
  senderUsername: string;
  senderFullName: string;
  receiverId: number;
  content: string;
  createdAt?: string | null;
  readAt?: string | null;
}
