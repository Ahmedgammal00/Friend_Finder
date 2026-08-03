# -*- coding: utf-8 -*-
from pathlib import Path
from textwrap import dedent

import arabic_reshaper
from bidi.algorithm import get_display
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "friend-finder-project-details.pdf"

PAGE_SIZE = A4
WIDTH, HEIGHT = PAGE_SIZE
MARGIN = 42
RIGHT = WIDTH - MARGIN
LEFT = MARGIN
CONTENT_WIDTH = RIGHT - LEFT

FONT_REGULAR = "ArabicRegular"
FONT_BOLD = "ArabicBold"
FONT_MONO = "Courier"


def register_fonts() -> None:
    regular = Path("C:/Windows/Fonts/tahoma.ttf")
    bold = Path("C:/Windows/Fonts/tahomabd.ttf")
    if not regular.exists():
        regular = Path("C:/Windows/Fonts/arial.ttf")
    if not bold.exists():
        bold = Path("C:/Windows/Fonts/arialbd.ttf")
    pdfmetrics.registerFont(TTFont(FONT_REGULAR, str(regular)))
    pdfmetrics.registerFont(TTFont(FONT_BOLD, str(bold)))


def is_arabic_text(text: str) -> bool:
    return any("\u0600" <= ch <= "\u06ff" for ch in text)


def rtl(text: str) -> str:
    return get_display(arabic_reshaper.reshape(str(text)))


def display_text(text: str) -> str:
    if is_arabic_text(text):
        return rtl(text)
    return str(text)


def clean(text: str) -> str:
    return " ".join(dedent(text).strip().split())


class PdfBuilder:
    def __init__(self, output: Path):
        output.parent.mkdir(parents=True, exist_ok=True)
        self.canvas = canvas.Canvas(str(output), pagesize=PAGE_SIZE)
        self.canvas.setTitle("Friend Finder - Detailed Project Document")
        self.canvas.setAuthor("Codex")
        self.canvas.setSubject("Arabic detailed explanation for the Friend Finder project")
        self.page_number = 0
        self.section_title = ""
        self.y = HEIGHT - MARGIN

    def save(self) -> None:
        self.canvas.save()

    def new_page(self, section_title: str = "") -> None:
        if self.page_number:
            self.footer()
            self.canvas.showPage()
        self.page_number += 1
        self.section_title = section_title
        self.y = HEIGHT - MARGIN
        if section_title:
            self.header(section_title)

    def header(self, section_title: str) -> None:
        c = self.canvas
        c.setFillColor(colors.HexColor("#172033"))
        c.setFont(FONT_BOLD, 12)
        c.drawRightString(RIGHT, HEIGHT - 30, rtl(section_title))
        c.setFillColor(colors.HexColor("#6B7788"))
        c.setFont("Helvetica", 8)
        c.drawString(LEFT, HEIGHT - 29, "Friend Finder")
        c.setStrokeColor(colors.HexColor("#D8E0EA"))
        c.setLineWidth(0.8)
        c.line(LEFT, HEIGHT - 38, RIGHT, HEIGHT - 38)
        self.y = HEIGHT - 62

    def footer(self) -> None:
        c = self.canvas
        c.setStrokeColor(colors.HexColor("#D8E0EA"))
        c.setLineWidth(0.6)
        c.line(LEFT, 30, RIGHT, 30)
        c.setFillColor(colors.HexColor("#6B7788"))
        c.setFont(FONT_REGULAR, 7.5)
        c.drawRightString(RIGHT, 17, rtl("وثيقة شرح مشروع Friend Finder"))
        c.setFont("Helvetica", 7.5)
        c.drawString(LEFT, 17, f"Page {self.page_number}")

    def ensure(self, needed: float) -> None:
        if self.y - needed < 55:
            self.new_page(self.section_title)

    def title(self, text: str, size: int = 20, gap: int = 18) -> None:
        self.ensure(size + gap)
        self.canvas.setFillColor(colors.HexColor("#172033"))
        self.canvas.setFont(FONT_BOLD, size)
        self.canvas.drawRightString(RIGHT, self.y, rtl(text))
        self.y -= size + gap

    def subtitle(self, text: str, size: int = 14, gap: int = 13) -> None:
        self.ensure(size + gap)
        self.canvas.setFillColor(colors.HexColor("#1F6A8A"))
        self.canvas.setFont(FONT_BOLD, size)
        self.canvas.drawRightString(RIGHT, self.y, rtl(text))
        self.y -= size + gap

    def paragraph(self, text: str, font_size: int = 10, line_height: int = 16, gap: int = 10) -> None:
        lines = self.wrap(text, CONTENT_WIDTH, FONT_REGULAR, font_size)
        self.ensure(len(lines) * line_height + gap)
        self.canvas.setFillColor(colors.HexColor("#263241"))
        self.canvas.setFont(FONT_REGULAR, font_size)
        for line in lines:
            self.canvas.drawRightString(RIGHT, self.y, rtl(line))
            self.y -= line_height
        self.y -= gap

    def bullet_list(self, items: list[str], font_size: int = 9.4, line_height: int = 15, gap: int = 10) -> None:
        for item in items:
            lines = self.wrap(item, CONTENT_WIDTH - 24, FONT_REGULAR, font_size)
            self.ensure(len(lines) * line_height + 5)
            self.canvas.setFillColor(colors.HexColor("#1F6A8A"))
            self.canvas.setFont(FONT_BOLD, font_size)
            self.canvas.drawRightString(RIGHT, self.y, "-")
            self.canvas.setFillColor(colors.HexColor("#263241"))
            self.canvas.setFont(FONT_REGULAR, font_size)
            text_right = RIGHT - 18
            for idx, line in enumerate(lines):
                self.canvas.drawRightString(text_right, self.y, rtl(line))
                self.y -= line_height
                if idx == 0:
                    text_right = RIGHT - 18
            self.y -= 1
        self.y -= gap

    def numbered_list(self, items: list[str], font_size: int = 9.4, line_height: int = 15, gap: int = 10) -> None:
        for idx, item in enumerate(items, start=1):
            prefix = f"{idx}."
            lines = self.wrap(item, CONTENT_WIDTH - 34, FONT_REGULAR, font_size)
            self.ensure(len(lines) * line_height + 5)
            self.canvas.setFillColor(colors.HexColor("#1F6A8A"))
            self.canvas.setFont("Helvetica-Bold", font_size)
            self.canvas.drawRightString(RIGHT, self.y, prefix)
            self.canvas.setFillColor(colors.HexColor("#263241"))
            self.canvas.setFont(FONT_REGULAR, font_size)
            for line in lines:
                self.canvas.drawRightString(RIGHT - 28, self.y, rtl(line))
                self.y -= line_height
            self.y -= 1
        self.y -= gap

    def card(self, title: str, body: str, accent: str = "#1F6A8A") -> None:
        lines = self.wrap(body, CONTENT_WIDTH - 30, FONT_REGULAR, 9)
        height = 31 + len(lines) * 14 + 14
        self.ensure(height + 8)
        c = self.canvas
        x = LEFT
        y = self.y - height
        c.setFillColor(colors.HexColor("#F6F8FB"))
        c.setStrokeColor(colors.HexColor("#D8E0EA"))
        c.roundRect(x, y, CONTENT_WIDTH, height, 7, stroke=1, fill=1)
        c.setFillColor(colors.HexColor(accent))
        c.rect(x + CONTENT_WIDTH - 6, y, 6, height, stroke=0, fill=1)
        c.setFillColor(colors.HexColor("#172033"))
        c.setFont(FONT_BOLD, 11)
        c.drawRightString(RIGHT - 16, self.y - 20, rtl(title))
        c.setFillColor(colors.HexColor("#344255"))
        c.setFont(FONT_REGULAR, 9)
        text_y = self.y - 40
        for line in lines:
            c.drawRightString(RIGHT - 16, text_y, rtl(line))
            text_y -= 14
        self.y = y - 10

    def two_column_cards(self, cards: list[tuple[str, str, str]]) -> None:
        col_gap = 14
        col_w = (CONTENT_WIDTH - col_gap) / 2
        x_right_col = LEFT + col_w + col_gap
        x_left_col = LEFT
        i = 0
        while i < len(cards):
            row_cards = cards[i : i + 2]
            heights = []
            prepared = []
            for title, body, accent in row_cards:
                lines = self.wrap(body, col_w - 26, FONT_REGULAR, 8.2)
                h = 31 + len(lines) * 12 + 12
                heights.append(h)
                prepared.append((title, lines, accent))
            row_h = max(heights)
            self.ensure(row_h + 12)
            top = self.y
            positions = [x_right_col, x_left_col]
            for idx, (title, lines, accent) in enumerate(prepared):
                x = positions[idx]
                y = top - row_h
                c = self.canvas
                c.setFillColor(colors.HexColor("#F6F8FB"))
                c.setStrokeColor(colors.HexColor("#D8E0EA"))
                c.roundRect(x, y, col_w, row_h, 7, stroke=1, fill=1)
                c.setFillColor(colors.HexColor(accent))
                c.rect(x + col_w - 5, y, 5, row_h, stroke=0, fill=1)
                c.setFillColor(colors.HexColor("#172033"))
                c.setFont(FONT_BOLD, 9.5)
                c.drawRightString(x + col_w - 14, top - 19, rtl(title))
                c.setFillColor(colors.HexColor("#344255"))
                c.setFont(FONT_REGULAR, 8.2)
                text_y = top - 36
                for line in lines:
                    c.drawRightString(x + col_w - 14, text_y, rtl(line))
                    text_y -= 12
            self.y = top - row_h - 12
            i += 2

    def ltr_code_block(self, lines: list[str]) -> None:
        line_height = 13
        height = 20 + len(lines) * line_height
        self.ensure(height + 8)
        c = self.canvas
        y = self.y - height
        c.setFillColor(colors.HexColor("#172033"))
        c.roundRect(LEFT, y, CONTENT_WIDTH, height, 7, stroke=0, fill=1)
        c.setFillColor(colors.HexColor("#D7E4F2"))
        c.setFont(FONT_MONO, 8.2)
        text_y = self.y - 18
        for line in lines:
            c.drawString(LEFT + 14, text_y, line)
            text_y -= line_height
        self.y = y - 12

    def mini_table(
        self,
        rows: list[tuple[str, str]],
        header_right: str,
        header_left: str,
        right_col_w: float = 155,
        row_h: float = 35,
        right_font_size: float = 8.5,
    ) -> None:
        table_h = 26 + len(rows) * row_h
        self.ensure(table_h + 12)
        c = self.canvas
        y_top = self.y
        left_col_w = CONTENT_WIDTH - right_col_w

        c.setFillColor(colors.HexColor("#22314B"))
        c.roundRect(LEFT, y_top - 26, CONTENT_WIDTH, 26, 6, stroke=0, fill=1)
        c.setFillColor(colors.white)
        c.setFont(FONT_BOLD, 9)
        c.drawRightString(RIGHT - 12, y_top - 17, rtl(header_right))
        c.drawRightString(LEFT + left_col_w - 12, y_top - 17, rtl(header_left))

        y = y_top - 26
        for idx, (right_value, left_value) in enumerate(rows):
            fill = "#FFFFFF" if idx % 2 == 0 else "#F6F8FB"
            c.setFillColor(colors.HexColor(fill))
            c.rect(LEFT, y - row_h, CONTENT_WIDTH, row_h, stroke=0, fill=1)
            c.setStrokeColor(colors.HexColor("#D8E0EA"))
            c.setLineWidth(0.5)
            c.line(LEFT, y - row_h, RIGHT, y - row_h)

            c.setFillColor(colors.HexColor("#172033"))
            c.setFont(FONT_BOLD, right_font_size)
            c.drawRightString(RIGHT - 12, y - 14, display_text(right_value))

            c.setFillColor(colors.HexColor("#344255"))
            c.setFont(FONT_REGULAR, 8)
            lines = self.wrap(left_value, left_col_w - 20, FONT_REGULAR, 8)
            text_y = y - 13
            for line in lines[:2]:
                c.drawRightString(LEFT + left_col_w - 12, text_y, rtl(line))
                text_y -= 11
            y -= row_h

        c.setStrokeColor(colors.HexColor("#D8E0EA"))
        c.roundRect(LEFT, y_top - table_h, CONTENT_WIDTH, table_h, 6, stroke=1, fill=0)
        c.line(LEFT + left_col_w, y_top - table_h, LEFT + left_col_w, y_top)
        self.y = y_top - table_h - 14

    def wrap(self, text: str, max_width: float, font: str, size: float) -> list[str]:
        paragraphs = dedent(text).strip().splitlines()
        output: list[str] = []
        for paragraph in paragraphs:
            paragraph = paragraph.strip()
            if not paragraph:
                output.append("")
                continue
            words = paragraph.split()
            current = ""
            for word in words:
                candidate = word if not current else current + " " + word
                rendered = display_text(candidate)
                if self.canvas.stringWidth(rendered, font, size) <= max_width:
                    current = candidate
                else:
                    if current:
                        output.append(current)
                    current = word
            if current:
                output.append(current)
        return output


def cover(builder: PdfBuilder) -> None:
    c = builder.canvas
    builder.new_page("")
    c.setFillColor(colors.HexColor("#172033"))
    c.rect(0, 0, WIDTH, HEIGHT, stroke=0, fill=1)

    c.setFillColor(colors.HexColor("#1F6A8A"))
    c.circle(80, HEIGHT - 96, 42, stroke=0, fill=1)
    c.setFillColor(colors.HexColor("#00A67E"))
    c.circle(WIDTH - 74, 120, 56, stroke=0, fill=1)
    c.setFillColor(colors.HexColor("#F6F8FB"))
    c.roundRect(46, 120, WIDTH - 92, HEIGHT - 240, 12, stroke=0, fill=1)

    c.setFillColor(colors.HexColor("#172033"))
    c.setFont("Helvetica-Bold", 30)
    c.drawCentredString(WIDTH / 2, HEIGHT - 210, "Friend Finder")
    c.setFont(FONT_BOLD, 21)
    c.drawCentredString(WIDTH / 2, HEIGHT - 248, rtl("وثيقة شرح المشروع التفصيلية"))
    c.setFont(FONT_REGULAR, 12)
    c.setFillColor(colors.HexColor("#526173"))
    c.drawCentredString(WIDTH / 2, HEIGHT - 278, rtl("تطبيق ويب للتواصل الاجتماعي باستخدام Spring Boot و Angular"))

    summary = [
        "تحليل الفكرة ونطاق المشروع",
        "شرح التكنولوجيات المستخدمة",
        "تقسيم الموديولات والطبقات",
        "تصميم قاعدة البيانات والـ REST APIs",
        "الأمن، رفع الملفات، الاختبارات، وخطة التنفيذ",
    ]
    y = HEIGHT - 355
    for item in summary:
        c.setFillColor(colors.HexColor("#1F6A8A"))
        c.roundRect(WIDTH / 2 + 120, y - 8, 10, 10, 3, stroke=0, fill=1)
        c.setFillColor(colors.HexColor("#263241"))
        c.setFont(FONT_REGULAR, 12)
        c.drawRightString(WIDTH / 2 + 105, y, rtl(item))
        y -= 31

    c.setFillColor(colors.HexColor("#6B7788"))
    c.setFont(FONT_REGULAR, 9)
    c.drawCentredString(WIDTH / 2, 155, rtl("تم إعداد الوثيقة كمرجع أساسي قبل البدء في تنفيذ الـ Backend والـ Frontend"))
    builder.footer()


def table_of_contents(builder: PdfBuilder) -> None:
    builder.new_page("جدول المحتويات")
    builder.title("محتوى الوثيقة", 20)
    items = [
        "فكرة المشروع والهدف العام",
        "نطاق المشروع وما الذي لن يتم تنفيذه",
        "التكنولوجيات المستخدمة في الـ Backend",
        "التكنولوجيات المستخدمة في الـ Frontend",
        "الهيكل المعماري للمشروع",
        "شرح موديولات الـ Backend",
        "تصميم قاعدة البيانات",
        "تصميم الـ REST APIs",
        "الأمن وتسجيل الدخول باستخدام JWT",
        "رفع الصور والفيديوهات",
        "الواجهة الأمامية وتجربة المستخدم",
        "الاختبارات، الأداء، وخطة التنفيذ",
    ]
    builder.numbered_list(items, font_size=11, line_height=19)
    builder.card(
        "الغرض من الوثيقة",
        "هذه الوثيقة ليست ERD فقط. هي مرجع كامل لفهم مشروع Friend Finder قبل كتابة الكود: ماذا سنبني، لماذا نستخدم كل تقنية، كيف نقسم النظام، وما ترتيب التنفيذ المناسب.",
        "#1F6A8A",
    )


def project_overview(builder: PdfBuilder) -> None:
    builder.new_page("فكرة المشروع")
    builder.title("فكرة مشروع Friend Finder", 20)
    builder.paragraph(
        "Friend Finder هو تطبيق ويب للتواصل الاجتماعي مستوحى من فكرة Facebook، لكنه مركز على الوظائف الاجتماعية الأساسية بدون شات أو مكالمات. المستخدم يستطيع إنشاء حساب، تسجيل الدخول، نشر منشورات نصية أو صور أو فيديوهات، إضافة أصدقاء، التفاعل مع منشورات الآخرين، وتعديل صفحته الشخصية."
    )
    builder.subtitle("هدف المشروع")
    builder.bullet_list(
        [
            "تطبيق عملي شامل على Spring Boot و Angular من خلال مشروع قريب من تطبيقات حقيقية.",
            "فهم العلاقات بين الجداول باستخدام JPA Relationships وربطها بقاعدة Oracle.",
            "بناء REST APIs منظمة وآمنة باستخدام JWT و Spring Security.",
            "تطبيق Pagination وتحسين الأداء في الصفحات التي تحتوي على بيانات كثيرة.",
            "بناء واجهة Angular احترافية تعرض Feed، Profile، Friends، Search، Images، Videos، Notifications.",
        ]
    )
    builder.subtitle("شكل تجربة المستخدم")
    builder.paragraph(
        "المستخدم يبدأ بإنشاء حساب أو تسجيل الدخول، ثم يدخل على Home Feed يرى منشوراته ومنشورات أصدقائه مرتبة من الأحدث للأقدم. من نفس التجربة يستطيع إنشاء منشور، عمل Like، كتابة Comment، زيارة بروفايلات المستخدمين، إرسال طلبات صداقة، ومتابعة الإشعارات."
    )
    builder.card(
        "نقطة مهمة",
        "المشروع يبدأ كنواة Social Media Core متماسكة. في V1 تم تنفيذ الإشعارات المحفوظة والرسائل المباشرة بين الأصدقاء المقبولين، بينما تظل المكالمات وحالة الاتصال خارج النطاق.",
        "#B56B45",
    )


def scope(builder: PdfBuilder) -> None:
    builder.new_page("نطاق المشروع")
    builder.title("نطاق المشروع بالتفصيل", 20)
    builder.subtitle("داخل نطاق المشروع")
    builder.two_column_cards(
        [
            ("Authentication", "Sign Up، Login، Logout، تشفير كلمة المرور، JWT، والتحقق من صحة البيانات.", "#1F6A8A"),
            ("Home Feed", "عرض منشورات المستخدم وأصدقائه بترتيب زمني من الأحدث للأقدم مع العدادات والتفاعل.", "#2B7A78"),
            ("Posts", "إنشاء وتعديل وحذف منشورات نصية أو تحتوي على صورة أو فيديو، مع صلاحيات للمالك فقط.", "#4B6584"),
            ("Friends", "إرسال طلب صداقة، قبول، رفض، حذف صديق، وعرض مستخدمين مقترحين.", "#B56B45"),
            ("Profile", "Cover Photo، Profile Picture، Full Name، About، Join Date، وتبويبات Posts و Images و Videos و About.", "#6F5BA7"),
            ("Interactions", "Like و Unlike، التعليقات، إشعارات محفوظة، ورسائل مباشرة بين الأصدقاء المقبولين.", "#3A7D44"),
            ("Notifications", "إشعارات طلبات الصداقة والقبول و Like و Comment، مع عداد unread وتعليم المقروء.", "#6A5A48"),
            ("Messages", "Thread مباشر، إرسال واستقبال رسائل، وتقييد المراسلة على الأصدقاء المقبولين.", "#2B7A78"),
        ]
    )
    builder.subtitle("خارج نطاق المشروع")
    builder.bullet_list(
        [
            "لا توجد Voice Calls أو Video Calls في V1.",
            "لا يوجد Voice Calls أو Video Calls.",
            "لا يوجد Online Status.",
            "لا توجد Real-Time Notifications في النسخة الأولى؛ الإشعارات محفوظة في قاعدة البيانات ويتم جلبها عند الطلب.",
        ]
    )


def backend_tech(builder: PdfBuilder) -> None:
    builder.new_page("Backend Technology Stack")
    builder.title("تكنولوجيات الـ Backend", 20)
    rows = [
        ("Java 21", "لغة البرمجة الأساسية. توفر أداء قوي، كتابة آمنة للكود، ومناسبة جدًا لتطبيقات Enterprise."),
        ("Spring Boot 3", "الإطار الرئيسي لبناء REST APIs بسرعة وتنظيم، مع Auto Configuration وهيكل واضح للمشروع."),
        ("Spring Security", "مسؤول عن حماية الـ APIs، إدارة صلاحيات الوصول، وربط JWT مع كل Request."),
        ("JWT Authentication", "آلية Stateless لتسجيل الدخول. بعد Login يحصل المستخدم على Token يرسله مع الطلبات التالية."),
        ("Spring Data JPA", "تسهيل التعامل مع قاعدة البيانات من خلال Repositories بدل كتابة SQL في كل عملية."),
        ("Hibernate", "ORM يحول الـ Entities إلى جداول وعلاقات داخل Oracle Database."),
        ("Oracle Database", "قاعدة البيانات التي سنحفظ فيها المستخدمين، المنشورات، العلاقات، الإشعارات، وسجل النشاط."),
        ("Maven", "إدارة Dependencies وتشغيل Build و Test للمشروع."),
        ("MapStruct", "تحويل من Entity إلى DTO والعكس بطريقة منظمة وسريعة بدل كتابة mapping يدوي كثير."),
        ("Bean Validation", "التحقق من المدخلات مثل email، طول كلمة المرور، وعدم إرسال قيم فارغة."),
        ("Lombok", "تقليل الكود المتكرر مثل getters, setters, constructors, builders."),
        ("Swagger OpenAPI", "توثيق وتجربة الـ REST APIs من المتصفح أثناء التطوير."),
    ]
    builder.mini_table(rows, "التقنية", "دورها في المشروع")


def frontend_tech(builder: PdfBuilder) -> None:
    builder.new_page("Frontend Technology Stack")
    builder.title("تكنولوجيات الـ Frontend", 20)
    rows = [
        ("Angular 17", "إطار الواجهة الأمامية. سنستخدمه لبناء صفحات منظمة، Routing، Components، Services، Guards، و Forms."),
        ("TypeScript", "يعطي Types واضحة للـ DTOs والـ API responses، ويقلل أخطاء الواجهة أثناء التطوير."),
        ("HTML", "بناء هيكل الصفحات والمكونات مثل Feed، Post Card، Profile Header، Sidebar."),
        ("CSS", "تنسيق الواجهة، ضبط الـ Layout، Responsive Design، وتحسين تجربة الاستخدام."),
        ("Bootstrap 5", "Grid system، forms، modals، buttons، utilities، وتصميم سريع ومنظم."),
        ("Bootstrap Icons", "أيقونات للأزرار مثل Like، Comment، Upload Image، Upload Video، Search، Notifications."),
    ]
    builder.mini_table(rows, "التقنية", "دورها في المشروع")
    builder.subtitle("طريقة ربط Angular بالـ Backend")
    builder.bullet_list(
        [
            "كل Module في Angular سيكون له Service مسؤول عن استدعاء REST APIs.",
            "JWT Token يتم حفظه بعد Login واستخدامه في Authorization Header من خلال HTTP Interceptor.",
            "Route Guards تمنع دخول الصفحات المحمية بدون تسجيل دخول.",
            "Reactive Forms تستخدم في Login، Sign Up، Create Post، Edit Profile، و Search.",
        ]
    )


def architecture(builder: PdfBuilder) -> None:
    builder.new_page("Architecture")
    builder.title("الهيكل المعماري للمشروع", 20)
    builder.paragraph(
        "سنستخدم Layered Architecture في الـ Backend. الهدف أن كل طبقة لها مسؤولية واضحة، بحيث لا يختلط كود الـ Controller مع منطق الأعمال أو الوصول لقاعدة البيانات."
    )
    builder.ltr_code_block(
        [
            "Controller  -> receives HTTP requests and returns API responses",
            "Service     -> contains business rules and orchestration",
            "Repository  -> talks to Oracle through Spring Data JPA",
            "Database    -> stores users, posts, media, friendships, notifications",
        ]
    )
    builder.subtitle("هيكل Packages المقترح")
    builder.ltr_code_block(
        [
            "com.friendfinder",
            "  auth",
            "    controller / service / dto / mapper",
            "  user",
            "    entity / repository / service / dto / mapper",
            "  post",
            "    entity / repository / service / controller",
            "  comment / like / friend / notification / activitylog / media",
            "  common",
            "    exception / security / config / response / validation",
        ]
    )
    builder.subtitle("لماذا هذا التقسيم؟")
    builder.bullet_list(
        [
            "يسهل اختبار كل جزء منفصل.",
            "يجعل إضافة Features جديدة أسهل بدون كسر باقي المشروع.",
            "يناسب أسلوب مشاريع الشركات لأن كل Module له حدود واضحة.",
            "يساعدنا في فصل DTOs عن Entities حتى لا نكشف شكل قاعدة البيانات مباشرة للواجهة.",
        ]
    )


def backend_modules_one(builder: PdfBuilder) -> None:
    builder.new_page("Backend Modules")
    builder.title("شرح موديولات الـ Backend - الجزء الأول", 18)
    builder.two_column_cards(
        [
            ("Authentication Module", "مسؤول عن Sign Up، Login، Logout، إنشاء JWT، تشفير كلمة المرور، والتحقق من بيانات الدخول.", "#1F6A8A"),
            ("User Module", "مسؤول عن بيانات الحساب الأساسية مثل username، email، fullName، role، enabled، والبحث عن المستخدم الحالي.", "#22314B"),
            ("Profile Module", "مسؤول عن عرض وتعديل بيانات البروفايل: about، profile photo، cover photo، join date، وتبويبات الصفحة.", "#6F5BA7"),
            ("Post Module", "مسؤول عن إنشاء وتعديل وحذف المنشورات، وربط المنشور بالميديا، وجلب Feed المستخدم والأصدقاء.", "#2B7A78"),
            ("Comment Module", "مسؤول عن إضافة التعليقات، عرضها بصفحات، وحذف التعليق بواسطة صاحبه.", "#4B6584"),
            ("Like Module", "مسؤول عن Like و Unlike وضمان أن المستخدم لا يعمل أكثر من Like على نفس المنشور.", "#3A7D44"),
        ]
    )


def backend_modules_two(builder: PdfBuilder) -> None:
    builder.new_page("Backend Modules")
    builder.title("شرح موديولات الـ Backend - الجزء الثاني", 18)
    builder.two_column_cards(
        [
            ("Friend Request Module", "إرسال طلب صداقة، منع الطلبات المكررة، قبول، رفض، إلغاء الطلب، وإنشاء Friendship عند القبول.", "#B56B45"),
            ("Friend Module", "عرض قائمة الأصدقاء، حذف صديق، وفحص هل المستخدمان أصدقاء قبل عرض بعض العمليات.", "#A05A2C"),
            ("Suggested Friends Module", "إرجاع 10 مستخدمين مقترحين مع استبعاد الأصدقاء الحاليين والطلبات المعلقة.", "#1F6A8A"),
            ("Search Module", "البحث عن المستخدمين بالاسم أو username مع Pagination وفتح صفحة البروفايل عند اختيار نتيجة.", "#087E8B"),
            ("Notification Module", "حفظ إشعارات مثل Like، Comment، Friend Request، Friend Accepted، مع read/unread.", "#6F5BA7"),
            ("Activity Log Module", "تسجيل أحداث مهمة مثل Login، Create Post، Like، Comment، Upload، Send Friend Request، Update Profile.", "#6A5A48"),
            ("Image Module", "رفع الصور، عرض صور المستخدم، ربط الصور بالمنشورات أو البروفايل أو الغلاف.", "#2B7A78"),
            ("Video Module", "رفع الفيديوهات، عرض فيديوهات المستخدم، وربط الفيديو بالمنشور.", "#4B6584"),
        ]
    )


def database_design(builder: PdfBuilder) -> None:
    builder.new_page("Database Design")
    builder.title("تصميم قاعدة البيانات", 20)
    builder.paragraph(
        "قاعدة البيانات مصممة حول المستخدم باعتباره مركز النظام. المستخدم ينشئ منشورات، يرفع ميديا، يكتب تعليقات، يعمل Like، يرسل أو يستقبل طلبات صداقة، يستقبل إشعارات، ويتم تسجيل أنشطته."
    )
    rows = [
        ("app_users", "جدول الحسابات والبروفايل الأساسي: username، email، password_hash، full_name، about، profile_photo_url، cover_photo_url."),
        ("posts", "منشورات المستخدمين، تحتوي caption، author_id، status، created_at، updated_at، deleted_at."),
        ("media_files", "بيانات الصور والفيديوهات المرفوعة: owner_id، media_type، usage_type، storage_url، content_type، file_size."),
        ("post_media", "جدول وسيط يربط المنشورات بالميديا، ويسمح بتوسيع المنشور لأكثر من ملف لاحقًا."),
        ("comments", "تعليقات المستخدمين على المنشورات، مع post_id و author_id و content."),
        ("post_likes", "الإعجابات على المنشورات، مع قيد unique يمنع تكرار Like من نفس المستخدم لنفس المنشور."),
        ("friend_requests", "طلبات الصداقة بين المستخدمين وحالتها: PENDING، ACCEPTED، REJECTED، CANCELLED."),
        ("friendships", "العلاقات المقبولة بين الأصدقاء، محفوظة كزوج مستخدمين بدون تكرار."),
        ("notifications", "إشعارات محفوظة في قاعدة البيانات، بها recipient، actor، type، message، is_read."),
        ("messages", "رسائل مباشرة بين sender و receiver، بها content، created_at، read_at، وتسمح بالمراسلة بين الأصدقاء المقبولين."),
        ("activity_logs", "سجل أنشطة المستخدمين مع action، entity_type، entity_id، metadata_json، ip_address، user_agent."),
    ]
    builder.mini_table(rows, "الجدول", "الوصف")
    builder.subtitle("أهم العلاقات")
    builder.bullet_list(
        [
            "User واحد يمكنه إنشاء Posts كثيرة.",
            "Post واحد يمكن أن يحتوي Comments كثيرة و Likes كثيرة.",
            "Post يمكن ربطه بصورة أو فيديو من خلال post_media.",
            "User يرسل ويستقبل Friend Requests.",
            "عند قبول Friend Request يتم إنشاء Friendship.",
            "Notifications و Activity Logs ترتبط بالمستخدمين لتتبع التفاعل والنشاط.",
        ]
    )


def api_design(builder: PdfBuilder) -> None:
    builder.new_page("REST APIs")
    builder.title("تصميم الـ REST APIs", 20)
    builder.paragraph(
        "الـ APIs ستكون RESTful، وتستخدم JSON في الطلبات والردود. كل API محمي يحتاج Authorization Header يحتوي Bearer Token، باستثناء Login و Sign Up. كل API يرجع Response موحد يحتوي data أو error message، ومعه status code مناسب مثل 200، 201، 400، 401، 403، 404."
    )
    rows = [
        ("POST /api/auth/signup", "إنشاء حساب جديد مع التحقق من الاسم والبريد وكلمة المرور."),
        ("POST /api/auth/login", "تسجيل الدخول وإرجاع JWT Token وبيانات المستخدم الأساسية."),
        ("GET /api/feed", "إرجاع منشورات المستخدم وأصدقائه بترتيب الأحدث مع Pagination."),
        ("POST /api/posts", "إنشاء منشور نصي أو منشور به صورة أو فيديو."),
        ("PUT /api/posts/{id}", "تعديل منشور، مسموح فقط لصاحب المنشور."),
        ("DELETE /api/posts/{id}", "حذف منشور، مسموح فقط لصاحب المنشور."),
        ("POST /api/posts/{id}/likes", "عمل Like على منشور."),
        ("DELETE /api/posts/{id}/likes", "إلغاء Like من منشور."),
        ("GET /api/posts/{id}/comments", "عرض تعليقات منشور بصفحات."),
        ("POST /api/posts/{id}/comments", "إضافة تعليق على منشور."),
        ("POST /api/friend-requests/{userId}", "إرسال طلب صداقة لمستخدم."),
        ("PUT /api/friend-requests/{id}/accept", "قبول طلب صداقة."),
        ("PUT /api/friend-requests/{id}/reject", "رفض طلب صداقة."),
        ("GET /api/v1/friends", "عرض الأصدقاء المقبولين للمستخدم الحالي."),
        ("GET /api/users/search", "البحث عن مستخدمين بالاسم أو username."),
        ("GET /api/v1/notifications", "عرض إشعارات المستخدم الحالي."),
        ("POST /api/v1/notifications/{id}/read", "تعليم إشعار كمقروء."),
        ("GET /api/v1/messages/thread/{userId}", "عرض محادثة مباشرة مع صديق مقبول."),
        ("POST /api/v1/messages/{userId}", "إرسال رسالة مباشرة إلى صديق مقبول."),
    ]
    builder.mini_table(rows, "Endpoint", "الاستخدام", right_col_w=245, row_h=36, right_font_size=7.6)


def security_flow(builder: PdfBuilder) -> None:
    builder.new_page("Security")
    builder.title("الأمن وتسجيل الدخول", 20)
    builder.subtitle("تدفق JWT")
    builder.numbered_list(
        [
            "المستخدم يرسل email أو username مع password إلى Login API.",
            "الـ Backend يبحث عن المستخدم ويتأكد أن كلمة المرور صحيحة باستخدام BCrypt.",
            "لو البيانات صحيحة، النظام ينشئ JWT Token يحتوي userId و username و role ووقت انتهاء.",
            "Angular يحفظ الـ Token ويرسله في كل طلب محمي داخل Authorization Header.",
            "JWT Filter في Spring Security يقرأ الـ Token ويتحقق منه ويضع المستخدم في SecurityContext.",
            "الخدمة تنفذ العملية فقط لو المستخدم مصرح له بها، مثل تعديل منشور يملكه هو فقط.",
        ]
    )
    builder.subtitle("نقاط الحماية المهمة")
    builder.bullet_list(
        [
            "كلمات المرور لا تحفظ كنص صريح، بل تحفظ مشفرة باستخدام BCrypt.",
            "النظام Stateless، أي لا يعتمد على Session داخل السيرفر.",
            "كل عمليات التعديل والحذف تحتاج تحقق ملكية Resource.",
            "Bean Validation يمنع إدخال بيانات ناقصة أو غير صحيحة.",
            "Global Exception Handler يرجع أخطاء مفهومة للواجهة بدل Stack Traces.",
        ]
    )


def media_handling(builder: PdfBuilder) -> None:
    builder.new_page("Media Upload")
    builder.title("رفع الصور والفيديوهات", 20)
    builder.paragraph(
        "المشروع يدعم رفع الصور والفيديوهات في المنشورات، بالإضافة إلى صورة البروفايل وصورة الغلاف. قاعدة البيانات لا تخزن الملف نفسه داخل الجدول، بل تخزن metadata ورابط التخزين."
    )
    builder.subtitle("خطوات رفع ملف")
    builder.numbered_list(
        [
            "Angular يرسل الملف باستخدام multipart/form-data.",
            "الـ Backend يتحقق من نوع الملف وحجمه وامتداده.",
            "يتم حفظ الملف في مكان تخزين مناسب، مثل local storage في مرحلة التطوير أو object storage لاحقًا.",
            "يتم إنشاء سجل في media_files يحتوي storage_url و media_type و owner_id.",
            "لو الملف خاص بمنشور، يتم ربطه بالمنشور في post_media.",
        ]
    )
    builder.subtitle("قواعد مهمة")
    builder.bullet_list(
        [
            "الصور تقبل content types مثل image/jpeg و image/png.",
            "الفيديوهات تقبل content types مثل video/mp4 في النسخة الأولى.",
            "يجب تحديد حد أقصى لحجم الصور والفيديوهات لمنع استهلاك التخزين.",
            "تعديل صورة البروفايل أو الغلاف ينشئ media_file جديد ويحدث رابط الصورة في app_users.",
        ]
    )


def frontend_experience(builder: PdfBuilder) -> None:
    builder.new_page("Frontend Experience")
    builder.title("الواجهة وتجربة المستخدم", 20)
    builder.subtitle("الصفحات الأساسية")
    builder.two_column_cards(
        [
            ("Login / Sign Up", "نماذج دخول وتسجيل بحقول واضحة ورسائل تحقق عند الخطأ.", "#1F6A8A"),
            ("Home Feed", "Composer لإنشاء منشور، قائمة Posts، Like، Comments، وعدادات التفاعل.", "#2B7A78"),
            ("Profile", "Cover، صورة شخصية، الاسم، About، وتبويبات Posts و Images و Videos و About.", "#6F5BA7"),
            ("Friends", "قائمة الأصدقاء، الطلبات الواردة، الطلبات المرسلة، وحذف صديق.", "#B56B45"),
            ("Suggested Friends", "عرض 10 مستخدمين مناسبين مع زر Send Request.", "#087E8B"),
            ("Search", "بحث بالاسم أو username، ونتائج تفتح Profile المستخدم.", "#4B6584"),
            ("Notifications", "قائمة إشعارات محفوظة مع حالة read/unread.", "#6A5A48"),
            ("Images / Videos", "معارض تعرض كل الصور أو الفيديوهات التي رفعها المستخدم.", "#3A7D44"),
        ]
    )
    builder.subtitle("مكونات متكررة")
    builder.bullet_list(
        [
            "Sidebar يحتوي Home، Friends، Images، Videos، Profile، Suggested Friends.",
            "Post Card يعرض صاحب المنشور، التاريخ، الوقت النسبي، caption، media، likes، comments.",
            "Profile Header يعرض cover photo و profile picture و full name و about.",
            "Pagination أو Infinite Scroll في الصفحات الكبيرة.",
        ]
    )


def performance_testing(builder: PdfBuilder) -> None:
    builder.new_page("Performance and Testing")
    builder.title("الأداء والاختبارات", 20)
    builder.subtitle("Pagination وتحسين الأداء")
    builder.bullet_list(
        [
            "Feed يجب أن يستخدم Pagination أو Infinite Scroll لأن عدد المنشورات قد يزيد بسرعة.",
            "Comments تحتاج Pagination داخل كل Post حتى لا نحمل كل التعليقات مرة واحدة.",
            "Search Results و Notifications و Friends Lists تحتاج Page و Size.",
            "Indexes مهمة على created_at و foreign keys و username/email للبحث السريع.",
            "DTOs تمنع تحميل بيانات غير مطلوبة وتحسن حجم Response.",
        ]
    )
    builder.subtitle("اختبار الـ APIs")
    builder.numbered_list(
        [
            "اختبار Sign Up و Login والحصول على Token.",
            "اختبار إنشاء منشور نصي ثم منشور بصورة ثم منشور بفيديو.",
            "اختبار Like و Unlike وعدّ الإعجابات.",
            "اختبار إضافة تعليق وحذفه بواسطة صاحبه.",
            "اختبار Friend Request من مستخدم لمستخدم آخر ثم قبول الطلب.",
            "اختبار Feed بعد تكوين علاقة صداقة.",
            "اختبار Search و Notifications و Activity Logs.",
            "اختبار حالات الخطأ: بدون Token، Token غير صالح، تعديل منشور ليس ملك المستخدم.",
        ]
    )
    builder.card(
        "Postman",
        "سنستخدم Postman Collections لتجربة كل Endpoint خطوة بخطوة. بعد ذلك يمكن إضافة Integration Tests داخل Spring Boot لضمان أن التغييرات المستقبلية لا تكسر السلوك الأساسي.",
        "#1F6A8A",
    )


def roadmap(builder: PdfBuilder) -> None:
    builder.new_page("Roadmap")
    builder.title("خطة تنفيذ المشروع", 20)
    builder.numbered_list(
        [
            "تثبيت التصميم الحالي: مراجعة المتطلبات، ERD، و Oracle Schema.",
            "تصميم REST APIs تفصيليًا وتحديد DTOs لكل Request و Response.",
            "إنشاء مشروع Spring Boot بإعدادات Maven و Security و Oracle Driver.",
            "تنفيذ Authentication Module: Sign Up، Login، JWT، Password Encoder.",
            "تنفيذ User و Profile Modules.",
            "تنفيذ Post و Media Modules ودعم رفع الصور والفيديوهات.",
            "تنفيذ Comments و Likes.",
            "تنفيذ Friend Requests و Friendships و Suggested Friends.",
            "تنفيذ Search و Notifications و Activity Logs و Direct Messages.",
            "توثيق Swagger وتجهيز Postman Collection.",
            "إنشاء مشروع Angular وربطه بالـ APIs.",
            "اختبارات نهائية وتحسين الأداء والتعامل مع الأخطاء.",
        ],
        font_size=10,
        line_height=17,
    )
    builder.subtitle("معيار نجاح النسخة الأولى")
    builder.bullet_list(
        [
            "المستخدم يستطيع التسجيل والدخول والخروج بشكل آمن.",
            "المستخدم يستطيع إنشاء منشورات والتفاعل معها.",
            "المستخدم يستطيع إدارة الأصدقاء وزيارة البروفايلات.",
            "الواجهة تعرض البيانات من الـ Backend فعليًا وليست بيانات ثابتة.",
            "كل الصفحات الكبيرة تستخدم Pagination أو Infinite Scroll.",
            "لا توجد Features خارج النطاق مثل Voice Calls أو Video Calls أو Online Status.",
        ]
    )


def final_notes(builder: PdfBuilder) -> None:
    builder.new_page("Summary")
    builder.title("الخلاصة", 20)
    builder.paragraph(
        "مشروع Friend Finder مناسب جدًا للتدريب العملي على بناء تطبيق Full Stack منظم. قوته أنه يجمع بين Authentication، علاقات قاعدة بيانات، رفع ملفات، تفاعل اجتماعي، صلاحيات، Pagination، وواجهة Angular متكاملة."
    )
    builder.card(
        "الخطوة التالية المقترحة",
        "بعد اعتماد هذه الوثيقة، أفضل خطوة هي تصميم REST APIs بالتفصيل: نحدد كل Endpoint، Request DTO، Response DTO، Status Codes، وقواعد الصلاحيات. بعدها ننشئ مشروع Spring Boot ونبدأ Module-by-Module.",
        "#2B7A78",
    )
    builder.subtitle("ملفات التصميم الموجودة داخل المشروع")
    builder.bullet_list(
        [
            "docs/requirements.md يحتوي المتطلبات الأساسية.",
            "docs/database/erd.md يحتوي ERD وعلاقات الجداول.",
            "docs/database/schema-oracle.sql يحتوي Oracle DDL.",
            "output/pdf/friend-finder-erd.pdf يحتوي ERD بصيغة PDF.",
            "output/pdf/friend-finder-project-details.pdf يحتوي هذه الوثيقة التفصيلية.",
        ]
    )


def main() -> None:
    register_fonts()
    builder = PdfBuilder(OUTPUT)
    cover(builder)
    table_of_contents(builder)
    project_overview(builder)
    scope(builder)
    backend_tech(builder)
    frontend_tech(builder)
    architecture(builder)
    backend_modules_one(builder)
    backend_modules_two(builder)
    database_design(builder)
    api_design(builder)
    security_flow(builder)
    media_handling(builder)
    frontend_experience(builder)
    performance_testing(builder)
    roadmap(builder)
    final_notes(builder)
    builder.save()
    print(OUTPUT)


if __name__ == "__main__":
    main()
