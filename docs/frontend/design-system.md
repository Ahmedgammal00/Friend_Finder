# Friend Finder Frontend Design System

## Direction

Friend Finder should feel like a calm, practical social workspace: familiar enough for feed, profile, friends, images, videos, and notifications, but cleaner and less noisy than a public social network. The interface should support repeated daily use, fast scanning, and clear actions.

No messenger, calls, active status, or online presence indicators are part of the product.

## Palette

| Token | Hex | Usage |
| --- | --- | --- |
| App background | `#F7F9FC` | Page background and empty areas |
| Surface | `#FFFFFF` | Panels, cards, modals, and tool areas |
| Surface muted | `#EEF3F8` | Secondary blocks and subtle input backgrounds |
| Primary | `#2563EB` | Main actions, active nav, brand mark |
| Primary soft | `#DBEAFE` | Selected states and soft primary backgrounds |
| Secondary | `#0F766E` | Success, trusted social signals, secondary emphasis |
| Secondary soft | `#CCFBF1` | Soft friend/status accents |
| Accent | `#F97316` | Media, highlights, warning attention |
| Accent soft | `#FFEDD5` | Soft media accents |
| Text primary | `#1E293B` | Main text |
| Text secondary | `#64748B` | Labels and supporting copy |
| Border | `#E2E8F0` | Card and control borders |
| Danger | `#DC2626` | Delete/report/block actions |

## Typography

- Primary UI font: `Inter`.
- Arabic-friendly fallback: `Cairo`.
- Base body size: `15px`.
- Body line height: `1.6`.
- Headings should be compact inside dashboards and panels; reserve large display text for true first-view hero moments only.
- Letter spacing stays `0`.

## Layout

- Desktop shell: left sidebar, central feed, right rail.
- Main max width: `1680px`.
- Desktop page padding: `24px`.
- Section gap: `24px`.
- Mobile layout collapses to one column; sidebar becomes a normal top block.
- Right rail moves below the feed on tablet and mobile.

## Shape And Depth

- Default radius: `8px`.
- Small radius: `6px`.
- Large radius: `12px`, only for avatars, media, or major panels.
- Avoid nested cards.
- Use light borders first; shadows stay subtle.

## Core Components

### Navigation

- Left navigation uses icon plus label.
- Active state uses primary color with `Primary soft`.
- Counts appear as compact pills.
- Keep navigation labels short.

### Buttons

- Icon-only buttons for common tools such as notification, filter, more, like, and comment.
- Text buttons only for clear commands such as `Publish`, `Add`, `View`, and `Edit Profile`.
- Primary action: blue filled button.
- Secondary action: white or muted surface with border.
- Destructive action: danger color, never primary.

### Feed Cards

- Each post shows avatar, author, handle, time, content, optional media, and actions.
- Image and video posts use stable aspect ratios to avoid layout shifts.
- Comments preview stays short and scan-friendly.
- The feed should not show chat controls.

### Composer

- Supports text, image, video, and poll entry points.
- The publish action is always visible.
- The composer should look ready for future form wiring but can start as static UI.

### Right Rail

- Suggested friends, notifications, and activity are separate panels.
- Suggested friend actions use `Add` and `View`.
- Notification unread state uses a small primary indicator.

## Responsive Behavior

- `>= 1400px`: three-column shell.
- `< 1400px`: right rail stacks below the main feed.
- `< 980px`: single-column shell, sidebar becomes non-sticky.
- `< 720px`: compact topbar, stacked actions, full-width buttons where needed.
- `< 520px`: hide non-essential chip text and keep controls touch-friendly.

## Accessibility

- Buttons need clear `aria-label` when icon-only.
- Interactive targets should be at least `40px` tall.
- Color is never the only signal for important states.
- Text contrast should remain readable on all soft backgrounds.

## Implementation Notes

- Bootstrap 5 provides base utilities and responsive helpers.
- Bootstrap Icons provide interface symbols.
- Project-level CSS variables live in `src/styles.scss`.
- Angular components should consume the same tokens and avoid one-off colors unless the token list is intentionally expanded.
