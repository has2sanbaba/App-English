"""Book-facing, non-infringing alignment metadata for original companion packs.

Only page ranges confirmed from inspected contents pages are marked VERIFIED. The
metadata links study topics and app-authored activities to book units; it never
contains publisher page scans, exercise text, song lyrics, or answer keys.
"""

BIG_ENGLISH_UNIT_STARTS = (4, 16, 28, 44, 56, 68, 84, 96, 108)
NEW_BIG_FUN_1_STUDENT_STARTS = (1, 15, 29, 43, 57, 71, 85, 99, 113)
NEW_BIG_FUN_2_STUDENT_STARTS = (1, 15, 29, 43, 57, 71, 85, 99, 113)
NEW_BIG_FUN_3_STUDENT_STARTS = (1, 15, 29, 43, 57, 71, 85, 99, 113)
NEW_BIG_FUN_1_WORKBOOK_STARTS = (1, 11, 21, 31, 41, 51, 61, 71, 81)

BIG_ENGLISH_SECTIONS = [
    ("Vocabulary", "واژگان"),
    ("Language patterns", "الگوهای زبانی"),
    ("Model dialogue and read-aloud", "گفت‌وگوی نمونه و بلندخوانی"),
    ("Phonics", "آواشناسی"),
    ("Content connection", "پیوند میان‌رشته‌ای"),
    ("Culture connection", "پیوند فرهنگی"),
    ("Values and practice review", "ارزش‌ها و مرور تمرین"),
]

NEW_BIG_FUN_SECTIONS = [
    ("Vocabulary and picture talk", "واژگان و گفت‌وگو دربارهٔ تصویر"),
    ("Oral language patterns", "الگوهای گفتاری"),
    ("Listen and answer", "گوش‌دادن و پاسخ‌گویی"),
    ("Phonics and read-aloud", "آواشناسی و بلندخوانی"),
    ("Content and world connections", "پیوند با دانش و جهان"),
    ("Original mini-story and dialogue", "داستانک و گفت‌وگوی تألیفی"),
    ("Review and speaking practice", "مرور و تمرین گفتاری"),
]


def _page_range(starts, number, width):
    start = starts[number - 1]
    return f"pp. {start}–{start + width - 1}"


LESSON_SELF_CHECKS = {
    1: ("I can recognize and say the key words.", "می‌توانم واژه‌های اصلی را تشخیص بدهم و بگویم."),
    2: ("I can use the model question and answer.", "می‌توانم از پرسش و پاسخ الگو استفاده کنم."),
    3: ("I can use the new words in a short conversation.", "می‌توانم واژه‌های تازه را در گفت‌وگویی کوتاه به‌کار ببرم."),
    4: ("I can notice and say the target sounds.", "می‌توانم صداهای هدف را تشخیص بدهم و بگویم."),
    5: ("I can connect this topic to something I know.", "می‌توانم موضوع درس را به دانسته‌هایم پیوند بدهم."),
    6: ("I can say what I learned and what I want to practise next.", "می‌توانم بگویم چه یاد گرفتم و چه چیزی را می‌خواهم بیشتر تمرین کنم."),
}


def get_lesson_self_check(order: int) -> dict:
    """Bilingual, child-friendly assessment prompt based on the lesson's stage."""
    english, persian = LESSON_SELF_CHECKS.get(order, LESSON_SELF_CHECKS[6])
    return {"selfCheckEn": english, "selfCheckFa": persian}


def get_book_alignment(pack_id: str, unit_number: int) -> dict:
    """Return factual references and section categories for a unit."""
    if pack_id == "be1" and unit_number == 0:
        student_pages = "pp. a–d"
        student_status = "VERIFIED"
        workbook_pages = ""
        workbook_status = "PENDING_VERIFICATION"
        sections = BIG_ENGLISH_SECTIONS
    elif pack_id.startswith("be"):
        student_pages = _page_range(BIG_ENGLISH_UNIT_STARTS, unit_number, 12)
        student_status = "VERIFIED"
        workbook_pages = ""
        workbook_status = "PENDING_VERIFICATION"
        sections = BIG_ENGLISH_SECTIONS
    elif pack_id == "nbf1":
        student_pages = _page_range(NEW_BIG_FUN_1_STUDENT_STARTS, unit_number, 14)
        student_status = "VERIFIED"
        workbook_pages = _page_range(NEW_BIG_FUN_1_WORKBOOK_STARTS, unit_number, 10)
        workbook_status = "VERIFIED"
        sections = NEW_BIG_FUN_SECTIONS
    elif pack_id in {"nbf2", "nbf3"}:
        starts = NEW_BIG_FUN_2_STUDENT_STARTS if pack_id == "nbf2" else NEW_BIG_FUN_3_STUDENT_STARTS
        student_pages = f"p. {starts[unit_number - 1]}"
        student_status = "VERIFIED"
        workbook_pages = ""
        workbook_status = "PENDING_VERIFICATION"
        sections = NEW_BIG_FUN_SECTIONS
    elif pack_id.startswith("nbf"):
        student_pages = ""
        student_status = "PENDING_VERIFICATION"
        workbook_pages = ""
        workbook_status = "PENDING_VERIFICATION"
        sections = NEW_BIG_FUN_SECTIONS
    else:
        student_pages = ""
        student_status = "PENDING_VERIFICATION"
        workbook_pages = ""
        workbook_status = "PENDING_VERIFICATION"
        sections = BIG_ENGLISH_SECTIONS

    return {
        "studentBookPages": student_pages,
        "studentBookPageStatus": student_status,
        "workbookPages": workbook_pages,
        "workbookPageStatus": workbook_status,
        "alignedSections": [{"en": en, "fa": fa} for en, fa in sections],
        "noteEn": "Original companion practice follows the book's unit topics; publisher pages and activities are not reproduced.",
        "noteFa": "تمرین‌های تألیفی با موضوع‌های این واحد هماهنگ‌اند؛ صفحه‌ها و فعالیت‌های ناشر بازنشر نشده‌اند.",
    }
