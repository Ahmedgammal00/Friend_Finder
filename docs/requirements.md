# Friend Finder - Requirements Baseline

This document is the baseline reference for the Friend Finder project. Future work for
database design, ERD, backend modules, frontend screens, and REST APIs should be
checked against it.

## Project Overview

Friend Finder is a social media web application inspired by Facebook. It allows users
to create personal accounts, publish posts, add friends, interact with other users'
posts, and manage their profiles.

The project intentionally does not include chat, messenger, voice calls, video calls,
or online status.

## Technology Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- Oracle Database
- Maven
- MapStruct
- Bean Validation
- Lombok
- Swagger OpenAPI

### Frontend

- Angular 17
- TypeScript
- HTML
- CSS
- Bootstrap 5
- Bootstrap Icons

## Functional Requirements

### Authentication

- Sign up
- Login
- Logout
- JWT authentication
- Password encryption
- Form validation

### Home Feed

The home feed displays:

- The current user's posts
- Friends' posts
- Posts ordered from newest to oldest

Each post displays:

- Profile picture
- Full name / username
- Publish date
- Relative time
- Caption
- Optional image
- Optional video
- Likes count
- Comments count
- Like / Unlike action
- Comments

### Posts

Users can create:

- Text posts
- Image posts
- Video posts

Only the post owner can:

- Edit the post
- Delete the post
- Edit the image
- Edit the video

### Friends

The system supports:

- Sending friend requests
- Accepting friend requests
- Rejecting friend requests
- Removing friends
- Showing 10 suggested friends

### Search

Users can be searched by:

- Full name
- Username

Selecting a search result opens that user's profile page.

### Profile

Each profile includes:

- Cover photo
- Profile picture
- Full name
- About
- Join date

Profile tabs:

- Posts
- Images
- Videos
- About

The profile owner can edit:

- Full name
- About
- Profile picture
- Cover photo

### Media

Users can view:

- All images uploaded by a user
- All videos uploaded by a user

### Likes

The system supports:

- Like
- Unlike
- Likes count

### Comments

The system supports:

- Adding comments
- Deleting comments by the comment owner
- Viewing all comments

### Notifications

Notifications are stored in the database. There are no real-time notifications.

Examples:

- A user liked your post
- A user commented on your post
- A user sent a friend request
- A user accepted your friend request

### Activity Log

The system logs important user actions, including:

- Login
- Logout
- Create post
- Edit post
- Delete post
- Like
- Unlike
- Comment
- Upload image
- Upload video
- Send friend request
- Accept friend request
- Update profile

### Sidebar

The sidebar contains:

- Home
- Friends
- Images
- Videos
- Profile
- Suggested Friends

### Pagination

Pages with large datasets should use pagination or infinite scroll, including:

- Posts
- Comments
- Friends
- Notifications
- Search results

## Backend Modules

- Authentication Module
- User Module
- Profile Module
- Post Module
- Comment Module
- Like Module
- Friend Module
- Friend Request Module
- Search Module
- Notification Module
- Activity Log Module
- Image Module
- Video Module

## Architecture

The backend will use layered architecture:

```text
Controller
Service
Repository
Oracle Database
```

Each module should generally include:

- Entity
- DTO
- Mapper using MapStruct
- Repository
- Service
- Service implementation
- Controller
- Validation
- Exception handling

## Security

The backend will use:

- Spring Security
- JWT authentication
- BCrypt password encoder
- Custom UserDetailsService
- JWT filter
- Stateless authentication

## Suggested Delivery Order

1. Requirements analysis
2. Database design: ERD and database schema
3. REST API design
4. Spring Boot project and package structure
5. Backend implementation module by module
6. API testing with Postman
7. Angular frontend implementation and API integration
8. Final testing and performance improvements
