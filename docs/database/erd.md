# Friend Finder - Database ERD

This ERD is based on the requirements baseline in `docs/requirements.md`.

## Design Decisions

- `app_users` stores account and profile data in one table for the first version.
- Uploaded images and videos are stored in `media_files`.
- Posts attach media through `post_media`, so a post can be text-only, image-based,
  video-based, or extended later to support multiple attachments.
- Friend requests are stored separately from accepted friendships.
- `friendships` stores one row per accepted pair using `user_id_one < user_id_two`.
- Notifications are persisted in the database and are not real-time.
- Activity logs are append-only audit records for important user actions.
- V1 includes direct messages between accepted friends. Voice/video calls and online-status infrastructure are deferred.

## ERD

```mermaid
erDiagram
    APP_USERS {
        NUMBER user_id PK
        VARCHAR2 username UK
        VARCHAR2 email UK
        VARCHAR2 password_hash
        VARCHAR2 full_name
        VARCHAR2 about
        VARCHAR2 profile_photo_url
        VARCHAR2 cover_photo_url
        VARCHAR2 role
        NUMBER enabled
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ updated_at
    }

    POSTS {
        NUMBER post_id PK
        NUMBER author_id FK
        VARCHAR2 caption
        VARCHAR2 status
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ updated_at
        TIMESTAMP_TZ deleted_at
    }

    MEDIA_FILES {
        NUMBER media_id PK
        NUMBER owner_id FK
        VARCHAR2 media_type
        VARCHAR2 usage_type
        VARCHAR2 storage_url
        VARCHAR2 original_filename
        VARCHAR2 content_type
        NUMBER file_size_bytes
        TIMESTAMP_TZ created_at
    }

    POST_MEDIA {
        NUMBER post_media_id PK
        NUMBER post_id FK
        NUMBER media_id FK
        NUMBER display_order
        TIMESTAMP_TZ created_at
    }

    COMMENTS {
        NUMBER comment_id PK
        NUMBER post_id FK
        NUMBER author_id FK
        VARCHAR2 content
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ updated_at
    }

    POST_LIKES {
        NUMBER like_id PK
        NUMBER post_id FK
        NUMBER user_id FK
        TIMESTAMP_TZ created_at
    }

    FRIEND_REQUESTS {
        NUMBER request_id PK
        NUMBER sender_id FK
        NUMBER receiver_id FK
        VARCHAR2 status
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ responded_at
    }

    FRIENDSHIPS {
        NUMBER friendship_id PK
        NUMBER user_id_one FK
        NUMBER user_id_two FK
        TIMESTAMP_TZ created_at
    }

    NOTIFICATIONS {
        NUMBER notification_id PK
        NUMBER recipient_id FK
        NUMBER actor_id FK
        VARCHAR2 notification_type
        VARCHAR2 entity_type
        NUMBER entity_id
        VARCHAR2 message
        NUMBER is_read
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ read_at
    }

    MESSAGES {
        NUMBER message_id PK
        NUMBER sender_id FK
        NUMBER receiver_id FK
        VARCHAR2 content
        TIMESTAMP_TZ created_at
        TIMESTAMP_TZ read_at
    }

    ACTIVITY_LOGS {
        NUMBER activity_id PK
        NUMBER user_id FK
        VARCHAR2 action
        VARCHAR2 entity_type
        NUMBER entity_id
        CLOB metadata_json
        VARCHAR2 ip_address
        VARCHAR2 user_agent
        TIMESTAMP_TZ created_at
    }

    APP_USERS ||--o{ POSTS : creates
    APP_USERS ||--o{ MEDIA_FILES : uploads
    POSTS ||--o{ POST_MEDIA : contains
    MEDIA_FILES ||--o{ POST_MEDIA : attaches
    POSTS ||--o{ COMMENTS : has
    APP_USERS ||--o{ COMMENTS : writes
    POSTS ||--o{ POST_LIKES : receives
    APP_USERS ||--o{ POST_LIKES : gives
    APP_USERS ||--o{ FRIEND_REQUESTS : sends
    APP_USERS ||--o{ FRIEND_REQUESTS : receives
    APP_USERS ||--o{ FRIENDSHIPS : first_user
    APP_USERS ||--o{ FRIENDSHIPS : second_user
    APP_USERS ||--o{ NOTIFICATIONS : receives
    APP_USERS ||--o{ NOTIFICATIONS : triggers
    APP_USERS ||--o{ MESSAGES : sends
    APP_USERS ||--o{ MESSAGES : receives
    APP_USERS ||--o{ ACTIVITY_LOGS : performs
```

## Feed Query Shape

The home feed should load posts where:

- `posts.author_id` is the current user; or
- `posts.author_id` belongs to one of the user's accepted friendships.

The result should be filtered to active posts and ordered by `posts.created_at DESC`.

## Suggested Friends Query Shape

Suggested friends should exclude:

- The current user
- Existing accepted friends
- Users with a pending friend request in either direction

The first version can return the newest 10 eligible users or use a simple mutual-friend
score later.
