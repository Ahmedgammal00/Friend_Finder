import {
  ActivityItem,
  ComposerAction,
  FeaturePost,
  FollowItem,
  FriendCard,
  MediaItem,
  MenuItem,
  ProfileInfo,
  TopNavItem
} from './social.models';

export const profile: ProfileInfo = {
  name: 'Sarah Cruiz',
  role: 'Creative Director',
  followers: '0 friends',
  avatarUrl:
    'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=240&q=80'
};

export const topNavItems: TopNavItem[] = [
  { label: 'Home', route: '/', icon: 'bi-house-door-fill', active: true },
  { label: 'Profile', route: '/profile', icon: 'bi-person-circle' },
  { label: 'Messages', route: '/messages', icon: 'bi-chat-dots-fill' }
];

export const menuItems: MenuItem[] = [
  { label: 'My Newsfeed', route: '/', icon: 'bi-journal-text', tone: '#8bc34a' },
  { label: 'Profile', route: '/profile', icon: 'bi-person-circle', tone: '#2ca7df' },
  { label: 'Friends', route: '/friends', icon: 'bi-people', tone: '#e91e63' },
  { label: 'Images', route: '/images', icon: 'bi-image-fill', tone: '#2196f3' },
  { label: 'Videos', route: '/videos', icon: 'bi-camera-video-fill', tone: '#dc4c64' }
];

export const composerActions: ComposerAction[] = [
  { label: 'Image', icon: 'bi-image' },
  { label: 'Video', icon: 'bi-camera-video' },
  { label: 'Map', icon: 'bi-geo-alt' }
];

export const featurePost: FeaturePost = {
  author: 'Alexis Clark',
  badge: 'following',
  avatarUrl: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=240&q=80',
  tone: '#2d9cd3',
  timeLabel: 'Published a photo about 3 mins ago',
  content:
    'Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.',
  imageUrl:
    'https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=1400&q=80',
  likes: 13,
  dislikes: 0,
  commentsPreview: [
    {
      author: 'Diana',
      text: 'Looks beautiful and clean.',
      avatar: 'D',
      tone: '#2d9cd3'
    },
    {
      author: 'John',
      text: 'This layout feels friendly and polished.',
      avatar: 'J',
      tone: '#8bc34a'
    }
  ]
};

export const friendCards: FriendCard[] = [
  {
    name: 'Sophia Lee',
    subtitle: 'Student at Harvard',
    relationship: 'My Friend',
    coverUrl:
      'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80',
    avatarUrl:
      'https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=240&q=80',
    tone: '#2d9cd3'
  },
  {
    name: 'John Doe',
    subtitle: 'Traveler',
    relationship: 'My Friend',
    coverUrl:
      'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1200&q=80',
    avatarUrl:
      'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=240&q=80',
    tone: '#8bc34a'
  },
  {
    name: 'Julia Cox',
    subtitle: 'Art Designer',
    relationship: 'My Friend',
    coverUrl:
      'https://images.unsplash.com/photo-1469521669194-babb45599def?auto=format&fit=crop&w=1200&q=80',
    avatarUrl:
      'https://images.unsplash.com/photo-1504593811423-6dd665756598?auto=format&fit=crop&w=240&q=80',
    tone: '#f39c12'
  },
  {
    name: 'Robert Cook',
    subtitle: 'Photographer at Photography',
    relationship: 'My Friend',
    coverUrl:
      'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=1200&q=80',
    avatarUrl:
      'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=240&q=80',
    tone: '#4caf50'
  }
];

export const followItems: FollowItem[] = [
  {
    name: 'Diana Amber',
    avatarUrl:
      'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=160&q=80',
    tone: '#2d9cd3'
  },
  {
    name: 'Cris Haris',
    avatarUrl:
      'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=160&q=80',
    tone: '#8bc34a'
  },
  {
    name: 'Brian Walton',
    avatarUrl:
      'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=160&q=80',
    tone: '#e91e63'
  },
  {
    name: 'Olivia Steward',
    avatarUrl:
      'https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=160&q=80',
    tone: '#f39c12'
  },
  {
    name: 'Sophia Page',
    avatarUrl:
      'https://images.unsplash.com/photo-1504593811423-6dd665756598?auto=format&fit=crop&w=160&q=80',
    tone: '#4caf50'
  }
];

export const activityItems: ActivityItem[] = [
  { name: 'Sarah', text: 'Commented on a photo', time: '5 mins ago' },
  { name: 'Sarah', text: 'Has posted a photo', time: 'an hour ago' },
  { name: 'Sarah', text: "Liked her friend's post", time: '4 hours ago' },
  { name: 'Sarah', text: 'Has shared an album', time: 'a day ago' }
];

export const mediaItems: MediaItem[] = [
  {
    title: 'Profile Photos',
    type: 'Image',
    imageUrl:
      'https://images.unsplash.com/photo-1469521669194-babb45599def?auto=format&fit=crop&w=1000&q=80',
    count: '48 photos'
  },
  {
    title: 'Travel Album',
    type: 'Image',
    imageUrl:
      'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1000&q=80',
    count: '24 photos'
  },
  {
    title: 'Short Updates',
    type: 'Video',
    imageUrl:
      'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1000&q=80',
    count: '19 videos'
  }
];
