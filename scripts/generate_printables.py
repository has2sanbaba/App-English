#!/usr/bin/env python3
"""
Generates 7 original, print-ready A4 PDFs for Zabanino (زبانینو) Cutouts & Printables.
Uses SIL OFL fonts (Vazirmatn + Nunito) and custom vector shapes — zero copyrighted scans.
"""

import json
from pathlib import Path
import arabic_reshaper
from bidi.algorithm import get_display
from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

ROOT = Path(__file__).resolve().parent.parent
FONT_DIR = ROOT / "app" / "src" / "main" / "res" / "font"
OUT_DIRS = [
    ROOT / "app" / "src" / "main" / "assets" / "printables",
    ROOT / "content" / "cutouts" / "printables",
]

pdfmetrics.registerFont(TTFont("Nunito", str(FONT_DIR / "nunito_regular.ttf")))
pdfmetrics.registerFont(TTFont("NunitoBold", str(FONT_DIR / "nunito_bold.ttf")))
pdfmetrics.registerFont(TTFont("Vazir", str(FONT_DIR / "vazirmatn_regular.ttf")))
pdfmetrics.registerFont(TTFont("VazirBold", str(FONT_DIR / "vazirmatn_bold.ttf")))

W, H = A4  # 595.27 x 841.89 pt


def fa(text: str) -> str:
    return get_display(arabic_reshaper.reshape(text))


def draw_header(c: canvas.Canvas, title_en: str, title_fa: str, subtitle_fa: str, accent_hex: str):
    accent = colors.HexColor(accent_hex)
    c.setFillColor(accent)
    c.roundRect(36, H - 108, W - 72, 72, 14, fill=1, stroke=0)
    c.setFillColor(colors.white)
    c.setFont("NunitoBold", 18)
    c.drawString(54, H - 64, f"Zabanino  |  {title_en}")
    c.setFont("VazirBold", 13)
    c.drawRightString(W - 54, H - 64, fa(title_fa))
    c.setFont("Vazir", 10)
    c.drawRightString(W - 54, H - 88, fa(subtitle_fa))
    # Footer
    c.setStrokeColor(colors.HexColor("#CBD5E1"))
    c.setLineWidth(0.7)
    c.line(36, 44, W - 36, 44)
    c.setFillColor(colors.HexColor("#64748B"))
    c.setFont("Nunito", 8.5)
    c.drawString(36, 28, "Zabanino — Learn a Language, Discover a New World! (A4 Printable)")
    c.setFont("Vazir", 8.5)
    c.drawRightString(W - 36, 28, fa("زبانینو • ساخته شده توسط سید مهراد و مرصاد حسینی"))


def load_unit_vocab(unit_id: str):
    p = ROOT / "app" / "src" / "main" / "assets" / "content" / f"{unit_id}.json"
    with open(p, encoding="utf-8") as f:
        return json.load(f)["vocabulary"]


def make_flashcards_pdf(filename, title_en, title_fa, subtitle_fa, accent_hex, vocab_items):
    for d in OUT_DIRS:
        d.mkdir(parents=True, exist_ok=True)
    primary = OUT_DIRS[0] / filename
    c = canvas.Canvas(str(primary), pagesize=A4)
    draw_header(c, title_en, title_fa, subtitle_fa, accent_hex)

    cols, rows = 2, 4
    margin_x, top_y = 36, H - 130
    gap = 14
    card_w = (W - 2 * margin_x - gap) / cols
    card_h = 152

    for idx, item in enumerate(vocab_items[:8]):
        col = idx % cols
        row = idx // cols
        x = margin_x + col * (card_w + gap)
        y = top_y - (row + 1) * card_h - row * gap

        # Dashed scissor cut border
        c.saveState()
        c.setStrokeColor(colors.HexColor(accent_hex))
        c.setDash(4, 3)
        c.setLineWidth(1.2)
        c.roundRect(x, y, card_w, card_h, 12, fill=0, stroke=1)
        c.restoreState()

        # Top color strip
        c.setFillColor(colors.HexColor("#F1F5F9"))
        c.roundRect(x + 8, y + card_h - 42, card_w - 16, 34, 8, fill=1, stroke=0)

        c.setFillColor(colors.HexColor("#0F172A"))
        c.setFont("NunitoBold", 17)
        c.drawCentredString(x + card_w / 2, y + card_h - 30, item["wordEn"])

        c.setFillColor(colors.HexColor(accent_hex))
        c.setFont("VazirBold", 14)
        c.drawCentredString(x + card_w / 2, y + card_h - 68, fa(item["meaningFa"]))

        c.setFillColor(colors.HexColor("#475569"))
        c.setFont("Vazir", 10)
        c.drawCentredString(x + card_w / 2, y + card_h - 90, fa(f"تلفظ: {item['pronunciationHintFa']}"))

        c.setFont("Nunito", 9.5)
        c.setFillColor(colors.HexColor("#334155"))
        c.drawCentredString(x + card_w / 2, y + 34, item["exampleEn"][:40])

        c.setStrokeColor(colors.HexColor("#CBD5E1"))
        c.line(x + 20, y + 18, x + card_w - 20, y + 18)
        c.setFont("Nunito", 7.5)
        c.setFillColor(colors.HexColor("#94A3B8"))
        c.drawCentredString(x + card_w / 2, y + 7, "Cut along dashed line  |  Draw or color your card!")

    c.showPage()
    c.save()
    # Mirror to content/cutouts/printables
    (OUT_DIRS[1] / filename).write_bytes(primary.read_bytes())


def make_matching_pdf(filename, title_en, title_fa, accent_hex, vocab_items):
    primary = OUT_DIRS[0] / filename
    c = canvas.Canvas(str(primary), pagesize=A4)
    draw_header(c, title_en, title_fa, "خط بکش و هر کلمه انگلیسی را به معنی فارسی درست وصل کن!", accent_hex)

    left_items = vocab_items[:10]
    right_items = left_items[3:] + left_items[:3]  # shuffled deterministic order
    start_y = H - 165
    step_y = 60

    for i, item in enumerate(left_items):
        y = start_y - i * step_y
        # Left English pill
        c.setFillColor(colors.HexColor("#EFF6FF"))
        c.setStrokeColor(colors.HexColor(accent_hex))
        c.roundRect(44, y, 180, 38, 10, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0F172A"))
        c.setFont("NunitoBold", 13)
        c.drawCentredString(134, y + 14, f"{i+1}.  {item['wordEn']}")
        c.circle(236, y + 19, 5, fill=0, stroke=1)

        # Right Persian pill
        ritem = right_items[i]
        c.setFillColor(colors.HexColor("#FAF5FF"))
        c.setStrokeColor(colors.HexColor("#7C3AED"))
        c.roundRect(W - 224, y, 180, 38, 10, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0F172A"))
        c.setFont("VazirBold", 12)
        c.drawCentredString(W - 134, y + 14, fa(ritem["meaningFa"]))
        c.circle(W - 236, y + 19, 5, fill=0, stroke=1)

    c.showPage()
    c.save()
    (OUT_DIRS[1] / filename).write_bytes(primary.read_bytes())


def make_boardgame_pdf(filename):
    primary = OUT_DIRS[0] / filename
    c = canvas.Canvas(str(primary), pagesize=A4)
    draw_header(
        c,
        "Zabanino Adventure Board Game (All Units)",
        "بازی رومیزی ماجراجویی زبانینو",
        "تاس بریز، مهره را حرکت بده و کلمه یا جمله انگلیسی هر خانه را بلند بگو!",
        "#0D9488",
    )

    tiles = [
        ("START!", "#22C55E"), ("Say 3 colors", "#38BDF8"), ("Name a pencil", "#818CF8"), ("Count 1-5", "#F59E0B"),
        ("Who's in your family?", "#A855F7"), ("Touch your nose!", "#14B8A6"), ("Say 2 body parts", "#0EA5E9"), ("STAR +1!", "#EAB308"),
        ("What are you wearing?", "#FB923C"), ("Name 2 clothes", "#EC4899"), ("Say a room", "#10B981"), ("Act: reading!", "#6366F1"),
        ("Draw a triangle", "#F97316"), ("Name 2 animals", "#22C55E"), ("What's the duck doing?", "#06B6D4"), ("BONUS JUMP!", "#EAB308"),
        ("Your favorite food?", "#EC4899"), ("Sweet or salty?", "#F43F5E"), ("Say 2 toys", "#3B82F6"), ("In, on, or under?", "#8B5CF6"),
        ("Count 11-15", "#0EA5E9"), ("Act: jumping!", "#10B981"), ("Play Rock-Paper-Scissors", "#F59E0B"), ("FINISH! YOU WIN!", "#7C3AED"),
    ]

    cols, rows = 4, 6
    mx, top_y = 42, H - 134
    gap = 10
    tw = (W - 2 * mx - (cols - 1) * gap) / cols
    th = 102

    for idx, (label, hex_col) in enumerate(tiles):
        r = idx // cols
        c_idx = idx % cols if r % 2 == 0 else (cols - 1 - (idx % cols))
        x = mx + c_idx * (tw + gap)
        y = top_y - (r + 1) * th - r * gap
        c.setFillColor(colors.HexColor(hex_col))
        c.roundRect(x, y, tw, th, 12, fill=1, stroke=0)
        c.setFillColor(colors.white)
        c.setFont("NunitoBold", 11)
        c.drawString(x + 8, y + th - 18, f"#{idx+1}")
        # Wrap text simply
        words = label.split()
        line1, line2 = "", ""
        for w in words:
            if len(line1 + " " + w) <= 15:
                line1 = (line1 + " " + w).strip()
            else:
                line2 = (line2 + " " + w).strip()
        c.setFont("NunitoBold", 10.5)
        c.drawCentredString(x + tw / 2, y + th / 2 + 4, line1)
        if line2:
            c.drawCentredString(x + tw / 2, y + th / 2 - 12, line2)

    c.showPage()
    c.save()
    (OUT_DIRS[1] / filename).write_bytes(primary.read_bytes())


def make_starters_sheet_pdf(filename):
    primary = OUT_DIRS[0] / filename
    c = canvas.Canvas(str(primary), pagesize=A4)
    draw_header(
        c,
        "Pre A1 Starters Practice Sheet",
        "برگه تمرین کمبریج استارترز",
        "کلمات را املا بنویس، جمله‌ها را کامل کن و سپرهای افتخار خودت را رنگ بزن!",
        "#4F46E5",
    )

    # Section 1: Spelling
    c.setFillColor(colors.HexColor("#1E293B"))
    c.setFont("NunitoBold", 13)
    c.drawString(42, H - 146, "1. Look at the scrambled letters and write the word:")
    c.setFont("VazirBold", 11)
    c.drawRightString(W - 42, H - 146, fa("۱. حروف را مرتب کن و کلمه درست را بنویس:"))

    puzzles = [
        ("p - e - n - c - i - l  (مداد)", "______"),
        ("m - o - t - h - e - r  (مادر)", "______"),
        ("a - p - p - l - e  (سیب)", "_____"),
        ("g - o - a - t  (بز)", "____"),
        ("b - a - l - l  (توپ)", "____"),
    ]
    y = H - 182
    for en_clue, blanks in puzzles:
        c.setFont("Nunito", 11.5)
        c.drawString(54, y, en_clue.split("(")[0].strip())
        c.setFont("Vazir", 11)
        c.drawString(230, y, fa(en_clue.split("(")[1].replace(")", "")))
        c.setStrokeColor(colors.HexColor("#6366F1"))
        c.line(340, y - 2, W - 54, y - 2)
        y -= 34

    # Section 2: Fill in sentences
    c.setFont("NunitoBold", 13)
    c.drawString(42, y - 16, "2. Complete the sentences (use: wearing / swimming / under / has):")
    y -= 48
    sents = [
        "1) The duck is _________________ in the pond.",
        "2) She is _________________ a red dress.",
        "3) The blocks are _________________ the desk.",
        "4) He _________________ pizza and salad.",
    ]
    c.setFont("Nunito", 11.5)
    for s in sents:
        c.drawString(54, y, s)
        y -= 34

    # Section 3: My Starters Shields
    y -= 20
    c.setFillColor(colors.HexColor("#EEF2FF"))
    c.roundRect(42, y - 150, W - 84, 150, 14, fill=1, stroke=0)
    c.setFillColor(colors.HexColor("#312E81"))
    c.setFont("NunitoBold", 13)
    c.drawString(60, y - 28, "3. My Starters Shields (Color your shields!):")
    c.setFont("VazirBold", 11)
    c.drawRightString(W - 60, y - 28, fa("۳. سپرهای افتخار من (رنگ بزن!):"))

    papers = ["Listening", "Reading & Writing", "Speaking"]
    for idx, pname in enumerate(papers):
        py = y - 64 - idx * 36
        c.setFillColor(colors.HexColor("#1E293B"))
        c.setFont("NunitoBold", 11)
        c.drawString(62, py, pname)
        for s in range(5):
            sx = 250 + s * 52
            c.setStrokeColor(colors.HexColor("#F59E0B"))
            c.setFillColor(colors.white)
            c.roundRect(sx, py - 6, 30, 22, 6, fill=1, stroke=1)

    c.showPage()
    c.save()
    (OUT_DIRS[1] / filename).write_bytes(primary.read_bytes())


def main():
    u1 = load_unit_vocab("unit_01")
    u2 = load_unit_vocab("unit_02")
    u3 = load_unit_vocab("unit_03")
    u4 = load_unit_vocab("unit_04")
    u5 = load_unit_vocab("unit_05")
    u6 = load_unit_vocab("unit_06")
    u7 = load_unit_vocab("unit_07")
    u8 = load_unit_vocab("unit_08")

    make_flashcards_pdf("cutout_01_classroom_flashcards.pdf", "Unit 1 Classroom Flashcards", "فلش‌کارت‌های وسایل کلاس", "کارت‌ها را روی خط‌چین ببر و تمرین کن!", "#2563EB", u1)
    make_matching_pdf("cutout_02_family_body_matching.pdf", "Units 2-3 Family & Body", "تطبیق خانواده و اعضای بدن", "#7C3AED", u2[:5] + u3[:5])
    make_flashcards_pdf("cutout_03_clothes_dressup_cards.pdf", "Unit 4 Clothes Word Cards", "کارت‌های لباس و رنگ‌ها", "کارت‌ها را ببر و لباس هر آب‌وهوا را انتخاب کن!", "#EA580C", u4)
    make_matching_pdf("cutout_04_home_farm_worksheets.pdf", "Units 5-6 Home & Farm", "کاربرگ خانه و حیوانات مزرعه", "#16A34A", u5[:5] + u6[:5])
    make_flashcards_pdf("cutout_05_party_toys_wordcards.pdf", "Units 7-8 Party & Toys", "کارت‌های جشن و اسباب‌بازی‌ها", "برای بازی حافظه روی میز دو نسخه چاپ کن!", "#DB2777", u7[:4] + u8[:4])
    make_boardgame_pdf("cutout_06_playtime_boardgame.pdf")
    make_starters_sheet_pdf("cutout_07_starters_practice_sheet.pdf")
    print("Generated all 7 A4 printable PDFs in assets/printables/ and content/cutouts/printables/!")


if __name__ == "__main__":
    main()
