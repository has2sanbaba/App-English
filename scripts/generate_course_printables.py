#!/usr/bin/env python3
"""Create original, course-specific printables from each bundled Zabanino learning pack.

The worksheets are generated from the app's original vocabulary, grammar, and dialogue data.
They do not reproduce publisher pages, exercises, images, or teacher-book wording.
"""
from __future__ import annotations

import json
import re
from pathlib import Path
from typing import Iterable

from arabic_reshaper import reshape
from bidi.algorithm import get_display
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets/content"
ASSET_PRINTABLES = ROOT / "app/src/main/assets/printables"
CONTENT = ROOT / "content"
MIRROR_PRINTABLES = CONTENT / "cutouts/printables"
FONT_DIR = ROOT / "app/src/main/res/font"
PAGE_W, PAGE_H = A4
INK = colors.HexColor("#172554")
MUTED = colors.HexColor("#475569")
PALE = colors.HexColor("#F1F5F9")


def _register_fonts() -> None:
    fonts = {
        "CourseNunito": FONT_DIR / "nunito_regular.ttf",
        "CourseNunitoBold": FONT_DIR / "nunito_bold.ttf",
        "CourseVazir": FONT_DIR / "vazirmatn_regular.ttf",
        "CourseVazirBold": FONT_DIR / "vazirmatn_bold.ttf",
    }
    for name, path in fonts.items():
        if name not in pdfmetrics.getRegisteredFontNames():
            pdfmetrics.registerFont(TTFont(name, str(path)))


def _fa(value: str) -> str:
    return get_display(reshape(value or ""))


def _write_wrapped(c: canvas.Canvas, text: str, x: float, y: float, width: float,
                   font: str, size: float, leading: float, color=INK, max_lines: int = 3) -> float:
    c.setFont(font, size)
    c.setFillColor(color)
    words = str(text or "").split()
    lines: list[str] = []
    line = ""
    for word in words:
        candidate = f"{line} {word}".strip()
        if line and pdfmetrics.stringWidth(candidate, font, size) > width:
            lines.append(line)
            line = word
        else:
            line = candidate
    if line:
        lines.append(line)
    if len(lines) > max_lines:
        lines = lines[:max_lines]
        last = lines[-1]
        while last and pdfmetrics.stringWidth(last + "…", font, size) > width:
            last = last[:-1]
        lines[-1] = last.rstrip() + "…"
    for line in lines:
        c.drawString(x, y, line)
        y -= leading
    return y


def _header(c: canvas.Canvas, series_title: str, title: str, subtitle: str, page_no: int, accent: str) -> None:
    c.setFillColor(colors.HexColor(accent))
    c.roundRect(32, PAGE_H - 92, PAGE_W - 64, 58, 12, fill=1, stroke=0)
    c.setFillColor(colors.white)
    c.setFont("CourseNunitoBold", 16)
    c.drawString(46, PAGE_H - 58, f"Zabanino • {series_title}")
    c.setFont("CourseNunitoBold", 12)
    c.drawRightString(PAGE_W - 46, PAGE_H - 78, title[:52])
    c.setFillColor(MUTED)
    c.setFont("CourseNunito", 8)
    c.drawString(36, 25, "Original Zabanino companion activity • not a publisher page")
    c.drawRightString(PAGE_W - 36, 25, f"{page_no}")
    c.setStrokeColor(colors.HexColor("#CBD5E1"))
    c.line(36, 39, PAGE_W - 36, 39)
    c.setFillColor(MUTED)
    c.setFont("CourseVazir", 9)
    c.drawRightString(PAGE_W - 42, PAGE_H - 108, _fa(subtitle))


def _course_data(manifest_path: Path) -> tuple[dict, list[dict]]:
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    units = []
    for unit_file in manifest.get("unitFiles", []):
        path = ASSETS / unit_file
        unit = json.loads(path.read_text(encoding="utf-8"))
        units.append(unit)
    if not units:
        raise ValueError(f"No units found for {manifest_path}")
    return manifest, units


def _slug_for_manifest(manifest_path: Path, manifest: dict) -> str:
    if manifest_path.parent == ASSETS:
        return "bigenglish_1"
    return re.sub(r"[^a-z0-9]+", "_", manifest_path.parent.name.lower()).strip("_")


def _make_vocab_cards(path: Path, series_title: str, units: list[dict], accent: str) -> None:
    c = canvas.Canvas(str(path), pagesize=A4)
    page_no = 0
    margin, gap = 34, 10
    columns, rows = 2, 4
    card_w = (PAGE_W - 2 * margin - gap) / 2
    card_h = 158
    for unit in units:
        vocab = unit.get("vocabulary", [])
        for start in range(0, max(1, len(vocab)), columns * rows):
            page_no += 1
            _header(c, series_title, "Word cards • cut, say and practise", unit.get("titleFa", "واژگان مجموعه"), page_no, accent)
            batch = vocab[start:start + columns * rows]
            for index, item in enumerate(batch):
                col, row = index % columns, index // columns
                x = margin + col * (card_w + gap)
                y = PAGE_H - 125 - (row + 1) * card_h - row * 9
                c.setStrokeColor(colors.HexColor(accent))
                c.setDash(4, 3)
                c.roundRect(x, y, card_w, card_h, 10, fill=0, stroke=1)
                c.setDash()
                c.setFillColor(PALE)
                c.roundRect(x + 9, y + card_h - 39, card_w - 18, 29, 7, fill=1, stroke=0)
                c.setFillColor(INK)
                c.setFont("CourseNunitoBold", 14)
                c.drawCentredString(x + card_w / 2, y + card_h - 29, item.get("wordEn", ""))
                c.setFillColor(colors.HexColor(accent))
                c.setFont("CourseVazirBold", 12)
                c.drawCentredString(x + card_w / 2, y + card_h - 62, _fa(item.get("meaningFa", "")))
                pronunciation = item.get("pronunciationHintFa", "").strip()
                if pronunciation:
                    c.setFillColor(MUTED)
                    c.setFont("CourseVazir", 9)
                    c.drawCentredString(x + card_w / 2, y + card_h - 82, _fa(f"تلفظ تقریبی: {pronunciation}"))
                c.setStrokeColor(colors.HexColor("#CBD5E1"))
                c.line(x + 14, y + 47, x + card_w - 14, y + 47)
                _write_wrapped(c, item.get("exampleEn", ""), x + 14, y + 34, card_w - 28,
                               "CourseNunito", 8.3, 10, MUTED, 2)
                c.setFont("CourseVazir", 7.5)
                c.setFillColor(MUTED)
                c.drawCentredString(x + card_w / 2, y + 9, "ببر • معنی را بگو • جمله بساز")
            c.showPage()
    c.save()


def _make_matching_sheets(path: Path, series_title: str, units: list[dict], accent: str) -> None:
    c = canvas.Canvas(str(path), pagesize=A4)
    for page_no, unit in enumerate(units, 1):
        _header(c, series_title, "Match the word and meaning", unit.get("titleFa", "تمرین واژگان"), page_no, accent)
        c.setFillColor(INK)
        c.setFont("CourseNunitoBold", 11)
        c.drawString(42, PAGE_H - 140, "Draw a line from each English word to its Persian meaning.")
        c.setFont("CourseVazir", 10)
        c.drawRightString(PAGE_W - 42, PAGE_H - 158, _fa("هر واژهٔ انگلیسی را به معنی درست وصل کن؛ از هر طرف که خواستی شروع کن."))
        vocab = unit.get("vocabulary", [])
        # Keep each activity readable; continue all vocabulary on following pages rather than silently truncating.
        chunks = [vocab[i:i + 8] for i in range(0, len(vocab), 8)] or [[]]
        for chunk_index, chunk in enumerate(chunks):
            if chunk_index:
                c.showPage()
                _header(c, series_title, "Match the word and meaning", f"{unit.get('titleFa', '')} • ادامه", page_no + chunk_index, accent)
            shuffled = list(chunk[2:] + chunk[:2]) if len(chunk) > 2 else list(reversed(chunk))
            top_y = PAGE_H - (190 if chunk_index == 0 else 144)
            row_h = 58
            for index, item in enumerate(chunk):
                y = top_y - index * row_h
                c.setFillColor(colors.HexColor("#EFF6FF"))
                c.setStrokeColor(colors.HexColor(accent))
                c.roundRect(42, y - 29, 200, 36, 9, fill=1, stroke=1)
                c.setFillColor(INK)
                c.setFont("CourseNunitoBold", 10.5)
                c.drawString(54, y - 7, f"{index + 1}. {item.get('wordEn', '')[:24]}")
                c.circle(253, y - 11, 4.5, fill=0, stroke=1)
                meaning = shuffled[index].get("meaningFa", "") if index < len(shuffled) else ""
                c.setFillColor(colors.HexColor("#FAF5FF"))
                c.setStrokeColor(colors.HexColor("#7C3AED"))
                c.roundRect(PAGE_W - 242, y - 29, 200, 36, 9, fill=1, stroke=1)
                c.setFillColor(INK)
                c.setFont("CourseVazirBold", 10)
                c.drawRightString(PAGE_W - 54, y - 7, _fa(meaning))
                c.circle(PAGE_W - 253, y - 11, 4.5, fill=0, stroke=1)
        c.showPage()
    c.save()


def _make_teacher_guide(path: Path, series_title: str, units: list[dict], accent: str) -> None:
    c = canvas.Canvas(str(path), pagesize=A4)
    for page_no, unit in enumerate(units, 1):
        title = unit.get("titleEn", f"Unit {page_no}")
        _header(c, series_title, f"Family & teacher activity • {title}", unit.get("titleFa", "راهنمای آموزش"), page_no, accent)
        y = PAGE_H - 145
        objective = next((x for x in unit.get("objectives", []) if x.get("en")), {})
        y = _write_wrapped(c, "Learning goal: " + objective.get("en", "Use this unit's vocabulary in a short conversation."), 42, y, PAGE_W - 84,
                           "CourseNunitoBold", 11, 15, INK, 3) - 8
        patterns = unit.get("grammarPatterns", [])
        if patterns:
            c.setFillColor(colors.HexColor(accent))
            c.setFont("CourseNunitoBold", 10)
            c.drawString(42, y, "Say and build")
            y -= 18
            for pattern in patterns[:2]:
                y = _write_wrapped(c, pattern.get("pattern", ""), 52, y, PAGE_W - 104,
                                   "CourseNunitoBold", 11, 15, INK, 3) - 4
                y = _write_wrapped(c, pattern.get("explanationEn", ""), 52, y, PAGE_W - 104,
                                   "CourseNunito", 9, 12, MUTED, 2) - 8
        dialogue = next((d for d in unit.get("dialogues", []) if d.get("lines")), None)
        if dialogue:
            c.setFillColor(colors.HexColor(accent))
            c.setFont("CourseNunitoBold", 10)
            c.drawString(42, y, "Take turns")
            y -= 16
            for line in dialogue.get("lines", [])[:4]:
                y = _write_wrapped(c, f"{line.get('speaker', 'A')}: {line.get('textEn', '')}", 52, y,
                                   PAGE_W - 104, "CourseNunito", 9.5, 13, INK, 2) - 2
            y -= 6
        c.setFillColor(colors.HexColor(accent))
        c.setFont("CourseNunitoBold", 10)
        c.drawString(42, y, "Try together")
        y -= 17
        prompts = [
            "1. Point to two pictures or objects. Take turns naming them in English.",
            "2. Use the model sentence to ask a new question about your own life.",
            "3. Learner: draw one example from this unit and label it with an English word.",
        ]
        for prompt in prompts:
            y = _write_wrapped(c, prompt, 52, y, PAGE_W - 104, "CourseNunito", 9.5, 13, INK, 2) - 3
        c.setFillColor(PALE)
        c.roundRect(42, 85, PAGE_W - 84, max(64, min(130, y - 105)), 10, fill=1, stroke=0)
        c.setFillColor(MUTED)
        c.setFont("CourseNunito", 9)
        c.drawString(56, 104, "Draw / write your own example here:")
        c.setStrokeColor(colors.HexColor("#94A3B8"))
        for line_y in [91, 77]:
            if line_y > 70:
                c.line(56, line_y, PAGE_W - 56, line_y)
        c.showPage()
    c.save()


def _copy_to_mirror(asset_pdf: Path) -> None:
    MIRROR_PRINTABLES.mkdir(parents=True, exist_ok=True)
    (MIRROR_PRINTABLES / asset_pdf.name).write_bytes(asset_pdf.read_bytes())


def validate_generated_course_printables() -> None:
    manifests = [ASSETS / "manifest.json", *sorted((ASSETS / "series").glob("*/manifest.json"))]
    seen_catalogs: set[str] = set()
    for manifest_path in manifests:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
        relative_catalog = manifest.get("cutoutsFile", "")
        catalog_path = ASSETS / relative_catalog
        if not relative_catalog or not catalog_path.is_file():
            raise ValueError(f"Missing course-specific cutout catalog for {manifest_path}")
        catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
        if len(catalog.get("items", [])) != 3:
            raise ValueError(f"Expected three generated printable activities in {catalog_path}")
        if catalog.get("id") in seen_catalogs:
            raise ValueError(f"A printable catalog is shared between courses: {catalog.get('id')}")
        seen_catalogs.add(catalog["id"])
        mirror_catalog = CONTENT / relative_catalog
        if not mirror_catalog.is_file() or mirror_catalog.read_bytes() != catalog_path.read_bytes():
            raise ValueError(f"Printable catalog mirror differs: {mirror_catalog}")
        for item in catalog["items"]:
            pdf = ROOT / "app/src/main/assets" / item["pdfAsset"]
            mirror_pdf = MIRROR_PRINTABLES / pdf.name
            if not pdf.is_file() or pdf.read_bytes()[:5] != b"%PDF-":
                raise ValueError(f"Generated PDF is missing or invalid: {pdf}")
            if not mirror_pdf.is_file() or mirror_pdf.read_bytes() != pdf.read_bytes():
                raise ValueError(f"Printable PDF mirror differs: {mirror_pdf}")


def generate_all_course_printables() -> int:
    _register_fonts()
    manifests = [ASSETS / "manifest.json", *sorted((ASSETS / "series").glob("*/manifest.json"))]
    total = 0
    for manifest_path in manifests:
        manifest, units = _course_data(manifest_path)
        slug = _slug_for_manifest(manifest_path, manifest)
        title = manifest.get("referenceBook", "Zabanino learning pack")
        if slug == "bigenglish_1":
            series_title = "Big English 1"
            accent = "#0891B2"
        elif slug.startswith("newbigfun"):
            series_title = "New Big Fun " + slug.rsplit("_", 1)[-1]
            accent = "#E11D48"
        else:
            series_title = "Big English " + slug.rsplit("_", 1)[-1]
            accent = "#0891B2"

        ASSET_PRINTABLES.mkdir(parents=True, exist_ok=True)
        items = []
        specs = [
            ("word_cards", "Vocabulary cards", "فلش‌کارت‌های واژگان این مجموعه", "Word Cards", "cut and say the vocabulary from every unit", _make_vocab_cards),
            ("matching", "Match words and meanings", "برگهٔ وصل‌کردنی واژه و معنی برای همهٔ واحدها", "Matching", "match the vocabulary in each unit", _make_matching_sheets),
            ("family_teacher", "Family & teacher mini-guide", "راهنمای کوتاه خانواده و آموزگار برای تمرین هر واحد", "Teacher Guide", "original speaking activities based on this pack's goals", _make_teacher_guide),
        ]
        all_words = [v.get("wordEn", "") for u in units for v in u.get("vocabulary", [])]
        for suffix, title_en, title_fa, category, description, builder in specs:
            filename = f"cutouts_{slug}_{suffix}.pdf"
            pdf_path = ASSET_PRINTABLES / filename
            builder(pdf_path, series_title, units, accent)
            _copy_to_mirror(pdf_path)
            items.append({
                "id": f"{slug}_{suffix}",
                "titleEn": f"{series_title} — {title_en}",
                "titleFa": f"{series_title} — {title_fa}",
                "category": category,
                "unitRef": "all",
                "pdfAsset": f"printables/{filename}",
                "descriptionFa": f"{series_title}: {description}، بر پایهٔ محتوای تمرینی اصیل همین مسیر.",
                "descriptionEn": f"Original {series_title} activity using this course's own vocabulary and unit goals; includes all units.",
                "cards": all_words[:12],
            })

        catalog = {
            "id": f"cutouts_{slug}",
            "titleEn": f"{series_title} Printables",
            "titleFa": f"برگه‌های چاپی {series_title}",
            "descriptionEn": f"Original family and classroom practice for {series_title}, generated from the selected Zabanino pack.",
            "descriptionFa": f"برگه‌های تمرین تألیفی و متناسب با مجموعهٔ {series_title}؛ محتوای هر برگه از مسیر انتخاب‌شده می‌آید.",
            "items": items,
        }
        relative_cutouts = "cutouts.json" if manifest_path.parent == ASSETS else f"series/{manifest_path.parent.name}/cutouts.json"
        catalog_asset = ASSETS / relative_cutouts
        catalog_mirror = CONTENT / relative_cutouts
        catalog_asset.parent.mkdir(parents=True, exist_ok=True)
        catalog_mirror.parent.mkdir(parents=True, exist_ok=True)
        payload = json.dumps(catalog, ensure_ascii=False, indent=2) + "\n"
        catalog_asset.write_text(payload, encoding="utf-8")
        catalog_mirror.write_text(payload, encoding="utf-8")

        manifest["cutoutsFile"] = relative_cutouts
        manifest_payload = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
        manifest_mirror = CONTENT / ("manifest.json" if manifest_path.parent == ASSETS else f"series/{manifest_path.parent.name}/manifest.json")
        manifest_path.write_text(manifest_payload, encoding="utf-8")
        manifest_mirror.write_text(manifest_payload, encoding="utf-8")
        total += len(items)
    return total


if __name__ == "__main__":
    count = generate_all_course_printables()
    validate_generated_course_printables()
    print(f"Generated and validated {count} course-specific printable activities across all learning packs.")
