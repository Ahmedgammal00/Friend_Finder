export interface TopNavItem {
  label: string;
  route: string;
  icon?: string;
  active?: boolean;
  caret?: boolean;
}

export interface MenuItem {
  label: string;
  route: string;
  icon: string;
  tone: string;
}

export interface ComposerAction {
  label: string;
  icon: string;
}

export interface CommentPreview {
  authorId?: number;
  author: string;
  text: string;
  avatar: string;
  tone: string;
}

export interface FeaturePost {
  id?: number;
  authorId?: number;
  author: string;
  badge: string;
  avatarUrl: string;
  tone: string;
  timeLabel: string;
  content: string;
  imageUrl: string;
  mediaUrl?: string;
  mediaType?: 'IMAGE' | 'VIDEO';
  likes: number;
  dislikes: number;
  commentsCount?: number;
  likedByCurrentUser?: boolean;
  commentsPreview: CommentPreview[];
}

export interface FriendCard {
  name: string;
  subtitle: string;
  relationship: string;
  coverUrl: string;
  avatarUrl: string;
  tone: string;
}

export interface FollowItem {
  name: string;
  avatarUrl: string;
  tone: string;
}

export interface ActivityItem {
  name: string;
  text: string;
  time: string;
}

export interface ProfileInfo {
  name: string;
  role: string;
  followers: string;
  avatarUrl: string;
}

export interface MediaItem {
  title: string;
  type: 'Image' | 'Video';
  imageUrl: string;
  count: string;
}
