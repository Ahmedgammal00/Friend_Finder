from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.pagesizes import A3, landscape
from reportlab.pdfgen import canvas


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "friend-finder-erd.pdf"

PAGE_SIZE = landscape(A3)
WIDTH, HEIGHT = PAGE_SIZE


def draw_footer(c: canvas.Canvas, page_number: int) -> None:
    c.setStrokeColor(colors.HexColor("#D7DEE8"))
    c.setLineWidth(0.6)
    c.line(36, 32, WIDTH - 36, 32)
    c.setFillColor(colors.HexColor("#607080"))
    c.setFont("Helvetica", 8)
    c.drawString(36, 18, "Friend Finder - Database ERD")
    c.drawRightString(WIDTH - 36, 18, f"Page {page_number}")


def draw_title(c: canvas.Canvas) -> None:
    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 25)
    c.drawString(36, HEIGHT - 45, "Friend Finder - Entity Relationship Diagram")
    c.setFillColor(colors.HexColor("#516173"))
    c.setFont("Helvetica", 10)
    c.drawString(
        38,
        HEIGHT - 63,
        "Baseline database design for Spring Boot 3, JPA, and Oracle Database.",
    )


def draw_badge(c: canvas.Canvas, x: float, y: float, text: str, fill: str) -> None:
    c.setFillColor(colors.HexColor(fill))
    c.roundRect(x, y - 3, 52, 16, 5, stroke=0, fill=1)
    c.setFillColor(colors.white)
    c.setFont("Helvetica-Bold", 7)
    c.drawCentredString(x + 26, y + 2, text)


def draw_entity(
    c: canvas.Canvas,
    name: str,
    fields: list[tuple[str, str]],
    x: float,
    y: float,
    w: float,
    header_color: str,
) -> tuple[float, float, float, float]:
    row_h = 15
    header_h = 28
    padding = 10
    h = header_h + padding + len(fields) * row_h + padding

    c.setFillColor(colors.white)
    c.setStrokeColor(colors.HexColor("#C9D4E1"))
    c.setLineWidth(1)
    c.roundRect(x, y, w, h, 7, stroke=1, fill=1)

    c.setFillColor(colors.HexColor(header_color))
    c.roundRect(x, y + h - header_h, w, header_h, 7, stroke=0, fill=1)
    c.rect(x, y + h - header_h, w, header_h / 2, stroke=0, fill=1)

    c.setFillColor(colors.white)
    c.setFont("Helvetica-Bold", 11)
    c.drawString(x + 10, y + h - 18, name)

    field_y = y + h - header_h - 15
    for field_name, kind in fields:
        if kind:
            fill = {
                "PK": "#2F6BFF",
                "FK": "#00A67E",
                "UK": "#C46A00",
            }.get(kind, "#7A869A")
            draw_badge(c, x + 9, field_y - 1, kind, fill)
            text_x = x + 68
        else:
            text_x = x + 12

        c.setFillColor(colors.HexColor("#263241"))
        c.setFont("Helvetica", 8.5)
        c.drawString(text_x, field_y + 1, field_name)
        field_y -= row_h

    return (x, y, w, h)


def make_entity_box(fields, x: float, y: float, w: float) -> tuple[float, float, float, float]:
    row_h = 15
    header_h = 28
    padding = 10
    h = header_h + padding + len(fields) * row_h + padding
    return (x, y, w, h)


def mid_left(box):
    x, y, _w, h = box
    return x, y + h / 2


def mid_right(box):
    x, y, w, h = box
    return x + w, y + h / 2


def top_mid(box):
    x, y, w, h = box
    return x + w / 2, y + h


def bottom_mid(box):
    x, y, w, _h = box
    return x + w / 2, y


def draw_arrow(c, start, end, label, color="#5B6B7C", above=True):
    sx, sy = start
    ex, ey = end
    c.setStrokeColor(colors.HexColor(color))
    c.setFillColor(colors.HexColor(color))
    c.setLineWidth(1.15)

    mx = (sx + ex) / 2
    c.line(sx, sy, mx, sy)
    c.line(mx, sy, mx, ey)
    c.line(mx, ey, ex, ey)

    direction = 1 if ex >= mx else -1
    arrow_x = ex - 5 * direction
    c.line(ex, ey, arrow_x, ey + 4)
    c.line(ex, ey, arrow_x, ey - 4)

    c.setFont("Helvetica", 7)
    c.setFillColor(colors.HexColor("#344255"))
    label_y = ey + 5 if above else ey - 12
    c.drawCentredString(mx, label_y, label)


def draw_relation_note(c: canvas.Canvas) -> None:
    x = 42
    y = 210
    w = 250
    h = 88
    c.setFillColor(colors.HexColor("#F5F7FA"))
    c.setStrokeColor(colors.HexColor("#D7DEE8"))
    c.roundRect(x, y, w, h, 7, stroke=1, fill=1)
    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 9.5)
    c.drawString(x + 14, y + h - 20, "APP_USERS is referenced by")
    c.setFillColor(colors.HexColor("#344255"))
    c.setFont("Helvetica", 8)
    note_lines = [
        "posts, media_files, comments,",
        "post_likes, friend_requests,",
        "friendships, notifications,",
        "and activity_logs.",
    ]
    line_y = y + h - 38
    for line in note_lines:
        c.drawString(x + 14, line_y, line)
        line_y -= 13


def draw_diagram_page(c: canvas.Canvas) -> None:
    draw_title(c)

    fields = {
        "APP_USERS": [
            ("user_id", "PK"),
            ("username", "UK"),
            ("email", "UK"),
            ("password_hash", ""),
            ("full_name", ""),
            ("about", ""),
            ("profile_photo_url", ""),
            ("cover_photo_url", ""),
            ("role", ""),
            ("enabled", ""),
            ("created_at", ""),
            ("updated_at", ""),
        ],
        "POSTS": [
            ("post_id", "PK"),
            ("author_id", "FK"),
            ("caption", ""),
            ("status", ""),
            ("created_at", ""),
            ("updated_at", ""),
            ("deleted_at", ""),
        ],
        "MEDIA_FILES": [
            ("media_id", "PK"),
            ("owner_id", "FK"),
            ("media_type", ""),
            ("usage_type", ""),
            ("storage_url", ""),
            ("original_filename", ""),
            ("content_type", ""),
            ("file_size_bytes", ""),
            ("created_at", ""),
        ],
        "POST_MEDIA": [
            ("post_media_id", "PK"),
            ("post_id", "FK"),
            ("media_id", "FK"),
            ("display_order", ""),
            ("created_at", ""),
        ],
        "COMMENTS": [
            ("comment_id", "PK"),
            ("post_id", "FK"),
            ("author_id", "FK"),
            ("content", ""),
            ("created_at", ""),
            ("updated_at", ""),
        ],
        "POST_LIKES": [
            ("like_id", "PK"),
            ("post_id", "FK"),
            ("user_id", "FK"),
            ("created_at", ""),
        ],
        "FRIEND_REQUESTS": [
            ("request_id", "PK"),
            ("sender_id", "FK"),
            ("receiver_id", "FK"),
            ("status", ""),
            ("created_at", ""),
            ("responded_at", ""),
        ],
        "FRIENDSHIPS": [
            ("friendship_id", "PK"),
            ("user_id_one", "FK"),
            ("user_id_two", "FK"),
            ("created_at", ""),
        ],
        "NOTIFICATIONS": [
            ("notification_id", "PK"),
            ("recipient_id", "FK"),
            ("actor_id", "FK"),
            ("notification_type", ""),
            ("entity_type", ""),
            ("entity_id", ""),
            ("message", ""),
            ("is_read", ""),
            ("created_at", ""),
            ("read_at", ""),
        ],
        "ACTIVITY_LOGS": [
            ("activity_id", "PK"),
            ("user_id", "FK"),
            ("action", ""),
            ("entity_type", ""),
            ("entity_id", ""),
            ("metadata_json", ""),
            ("ip_address", ""),
            ("user_agent", ""),
            ("created_at", ""),
        ],
    }

    layout = {
        "APP_USERS": (42, 315, 250, "#22314B"),
        "POSTS": (360, 572, 225, "#1F6A8A"),
        "POST_MEDIA": (650, 592, 210, "#4B6584"),
        "MEDIA_FILES": (930, 500, 225, "#087E8B"),
        "COMMENTS": (360, 358, 225, "#2B7A78"),
        "POST_LIKES": (650, 390, 210, "#3A7D44"),
        "FRIEND_REQUESTS": (360, 130, 225, "#B56B45"),
        "FRIENDSHIPS": (650, 160, 210, "#A05A2C"),
        "NOTIFICATIONS": (930, 275, 225, "#6F5BA7"),
        "ACTIVITY_LOGS": (930, 70, 225, "#6A5A48"),
    }
    boxes = {
        name: make_entity_box(fields[name], x, y, w)
        for name, (x, y, w, _color) in layout.items()
    }

    c.setStrokeAlpha(0.85)
    draw_arrow(c, mid_right(boxes["POSTS"]), mid_left(boxes["POST_MEDIA"]), "1 to many attachments", "#4B6584")
    draw_arrow(c, mid_right(boxes["POST_MEDIA"]), mid_left(boxes["MEDIA_FILES"]), "many to 1 media", "#4B6584", False)
    draw_arrow(c, bottom_mid(boxes["POSTS"]), top_mid(boxes["COMMENTS"]), "1 to many comments", "#2B7A78")
    draw_arrow(c, bottom_mid(boxes["POST_MEDIA"]), top_mid(boxes["POST_LIKES"]), "posts receive likes", "#3A7D44")
    draw_arrow(c, mid_right(boxes["APP_USERS"]), mid_left(boxes["FRIEND_REQUESTS"]), "sends / receives", "#B56B45", False)
    draw_arrow(c, mid_right(boxes["FRIEND_REQUESTS"]), mid_left(boxes["FRIENDSHIPS"]), "accepted creates", "#A05A2C")
    c.setStrokeAlpha(1)

    for name, (x, y, w, color) in layout.items():
        draw_entity(c, name, fields[name], x, y, w, color)

    draw_relation_note(c)

    c.setFillColor(colors.HexColor("#F5F7FA"))
    c.setStrokeColor(colors.HexColor("#D7DEE8"))
    c.roundRect(42, 88, 250, 112, 7, stroke=1, fill=1)
    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 10)
    c.drawString(58, 174, "Legend")
    legend_items = [("PK", "#2F6BFF", "Primary key"), ("FK", "#00A67E", "Foreign key"), ("UK", "#C46A00", "Unique key")]
    y = 150
    for badge, color, text in legend_items:
        draw_badge(c, 58, y, badge, color)
        c.setFillColor(colors.HexColor("#344255"))
        c.setFont("Helvetica", 8.5)
        c.drawString(118, y + 1, text)
        y -= 24

    c.setFillColor(colors.HexColor("#607080"))
    c.setFont("Helvetica", 8)
    c.drawString(42, 52, "V1 includes direct messages; voice/video calls and online-status structures remain deferred.")

    draw_footer(c, 1)


def draw_wrapped_text(c, text, x, y, max_width, line_height, font="Helvetica", size=9):
    words = text.split()
    line = ""
    c.setFont(font, size)
    for word in words:
        candidate = f"{line} {word}".strip()
        if c.stringWidth(candidate, font, size) <= max_width:
            line = candidate
        else:
            c.drawString(x, y, line)
            y -= line_height
            line = word
    if line:
        c.drawString(x, y, line)
        y -= line_height
    return y


def draw_section(c, title, items, x, y, width):
    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 13)
    c.drawString(x, y, title)
    y -= 20
    c.setFillColor(colors.HexColor("#344255"))
    for item in items:
        c.setFont("Helvetica-Bold", 9)
        c.drawString(x, y, "-")
        y = draw_wrapped_text(c, item, x + 14, y, width - 14, 13, "Helvetica", 9)
        y -= 2
    return y - 8


def draw_summary_page(c: canvas.Canvas) -> None:
    draw_title(c)

    left_x = 48
    right_x = 620
    top_y = HEIGHT - 105

    tables = [
        "app_users: account, credentials, profile basics, role, enabled flag.",
        "posts: user-authored text content with active/deleted status.",
        "media_files: uploaded image/video metadata and storage URLs.",
        "post_media: attachment bridge between posts and uploaded media.",
        "comments: comments written by users on posts.",
        "post_likes: one like per user per post.",
        "friend_requests: pending, accepted, rejected, or cancelled friend requests.",
        "friendships: accepted friend pairs stored once using user_id_one < user_id_two.",
        "notifications: persisted notifications without real-time delivery.",
        "messages: direct message content exchanged between accepted friends.",
        "activity_logs: append-only records for major user actions.",
    ]

    relationships = [
        "APP_USERS 1 to many POSTS.",
        "APP_USERS 1 to many MEDIA_FILES.",
        "POSTS 1 to many COMMENTS and POST_LIKES.",
        "APP_USERS 1 to many COMMENTS and POST_LIKES.",
        "POSTS many to many MEDIA_FILES through POST_MEDIA.",
        "APP_USERS sends and receives FRIEND_REQUESTS.",
        "Accepted FRIEND_REQUESTS create FRIENDSHIPS.",
        "APP_USERS receives and triggers NOTIFICATIONS.",
        "APP_USERS sends and receives MESSAGES between accepted friends.",
        "APP_USERS performs ACTIVITY_LOGS.",
    ]

    constraints = [
        "Case-insensitive unique indexes protect username and email.",
        "Pending friend requests are unique per unordered user pair.",
        "Accepted friendships are unique per unordered user pair.",
        "Post likes are unique by post_id and user_id.",
        "Pagination is expected for posts, comments, friends, notifications, and search results.",
        "Home feed uses current user posts plus accepted friends' posts ordered by newest first.",
        "Suggested friends exclude self, accepted friends, and pending requests in either direction.",
    ]

    y = draw_section(c, "Main Tables", tables, left_x, top_y, 510)
    draw_section(c, "Core Constraints and Query Notes", constraints, left_x, y, 510)

    draw_section(c, "Relationships", relationships, right_x, top_y, 510)

    c.setFillColor(colors.HexColor("#F5F7FA"))
    c.setStrokeColor(colors.HexColor("#D7DEE8"))
    c.roundRect(right_x, 135, 500, 90, 8, stroke=1, fill=1)
    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 11)
    c.drawString(right_x + 16, 195, "Implementation Note")
    c.setFillColor(colors.HexColor("#344255"))
    draw_wrapped_text(
        c,
        "This PDF is generated from the current database design files. If the ERD changes, rerun scripts/generate_erd_pdf.py to refresh the downloadable artifact.",
        right_x + 16,
        175,
        468,
        13,
        "Helvetica",
        9,
    )

    draw_footer(c, 2)


def main() -> None:
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    c = canvas.Canvas(str(OUTPUT), pagesize=PAGE_SIZE)
    c.setTitle("Friend Finder ERD")
    c.setAuthor("Codex")
    c.setSubject("Friend Finder database entity relationship diagram")

    draw_diagram_page(c)
    c.showPage()
    draw_summary_page(c)
    c.save()

    print(OUTPUT)


if __name__ == "__main__":
    main()
