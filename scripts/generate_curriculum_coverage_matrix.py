#!/usr/bin/env python3
"""Build an auditable inventory of current app lessons against registered book levels.

This is a candidate mapping inventory, not proof of page-by-page coverage. Source learning
objectives are intentionally left unverified until each relevant source page/section is
reviewed and linked to an independently authored app activity.
"""
import csv
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets/content"
CATALOG = ASSETS / "series_catalog.json"
OUTPUT = ROOT / "docs/curriculum-coverage-matrix.csv"
FIELDS = [
    "series_id", "series_title", "edition_id", "edition_title", "level_id", "level_number",
    "unit_id", "unit_order", "source_unit_topic", "student_book_pages", "student_page_reference_status",
    "workbook_pages", "workbook_page_reference_status", "source_objectives_status",
    "lesson_id", "lesson_order", "lesson_title", "lesson_kind", "app_lesson_objectives",
    "app_vocabulary_targets", "app_grammar_targets", "app_skills_present", "app_activity_ids",
    "app_activity_types", "app_component_inventory", "coverage_status", "gap_notes",
]


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def build_rows():
    catalog = read_json(CATALOG)
    rows = []
    for series in catalog.get("series", []):
        for level in sorted(series.get("levels", []), key=lambda item: item["levelNumber"]):
            manifest_path = level.get("currentContentManifest")
            if not manifest_path:
                rows.append({
                    "series_id": series["seriesId"], "series_title": series["titleEn"],
                    "edition_id": series["editionId"], "edition_title": series["editionTitle"],
                    "level_id": level["levelId"], "level_number": level["levelNumber"],
                    "source_objectives_status": "SOURCE_OBJECTIVES_NOT_EXTRACTED",
                    "coverage_status": "NOT_IMPLEMENTED",
                    "gap_notes": "No app content package is registered for this level.",
                })
                continue

            manifest = read_json(ASSETS / manifest_path)
            for unit_file in manifest.get("unitFiles", []):
                unit = read_json(ASSETS / unit_file)
                alignment = unit.get("bookAlignment", {})
                vocab = {item["id"]: item.get("wordEn", "") for item in unit.get("vocabulary", [])}
                exercises = {item["id"]: item for item in unit.get("exercises", [])}
                grammar = [item.get("pattern", "") for item in unit.get("grammarPatterns", [])]
                components = {
                    "vocabulary": len(unit.get("vocabulary", [])),
                    "grammarPatterns": len(unit.get("grammarPatterns", [])),
                    "dialogues": len(unit.get("dialogues", [])),
                    "phonicsWords": len(unit.get("phonics", {}).get("blendWords", [])),
                    "clilProject": bool(unit.get("clil", {}).get("projectPromptEn")),
                    "storyPanels": len(unit.get("story", {}).get("panels", [])),
                    "culture": bool(unit.get("culture", {}).get("titleEn")),
                    "values": bool(unit.get("values", {}).get("titleEn")),
                }
                lessons = unit.get("lessons", [])
                if not lessons:
                    rows.append({
                        "series_id": series["seriesId"], "series_title": series["titleEn"],
                        "edition_id": series["editionId"], "edition_title": series["editionTitle"],
                        "level_id": level["levelId"], "level_number": level["levelNumber"],
                        "unit_id": unit.get("id", ""), "unit_order": unit.get("order", ""),
                        "source_unit_topic": unit.get("titleEn", ""),
                        "student_book_pages": alignment.get("studentBookPages", ""),
                        "student_page_reference_status": alignment.get("studentBookPageStatus", "PENDING_VERIFICATION"),
                        "workbook_pages": alignment.get("workbookPages", ""),
                        "workbook_page_reference_status": alignment.get("workbookPageStatus", "PENDING_VERIFICATION"),
                        "source_objectives_status": "SOURCE_OBJECTIVES_NOT_EXTRACTED",
                        "coverage_status": "NO_APP_LESSON_RECORD",
                        "gap_notes": "Unit has no lesson records in its app content file.",
                    })
                    continue

                for lesson in lessons:
                    linked_vocab = [vocab[item] for item in lesson.get("vocabularyIds", []) if item in vocab]
                    linked_exercises = [item for item in lesson.get("exerciseIds", []) if item in exercises]
                    exercise_types = sorted({exercises[item].get("type", "") for item in linked_exercises})
                    lesson_objectives = lesson.get("objectives", [])
                    rows.append({
                        "series_id": series["seriesId"], "series_title": series["titleEn"],
                        "edition_id": series["editionId"], "edition_title": series["editionTitle"],
                        "level_id": level["levelId"], "level_number": level["levelNumber"],
                        "unit_id": unit.get("id", ""), "unit_order": unit.get("order", ""),
                        "source_unit_topic": unit.get("titleEn", ""),
                        "student_book_pages": alignment.get("studentBookPages", ""),
                        "student_page_reference_status": alignment.get("studentBookPageStatus", "PENDING_VERIFICATION"),
                        "workbook_pages": alignment.get("workbookPages", ""),
                        "workbook_page_reference_status": alignment.get("workbookPageStatus", "PENDING_VERIFICATION"),
                        "source_objectives_status": "SOURCE_OBJECTIVES_NOT_EXTRACTED",
                        "lesson_id": lesson.get("id", ""), "lesson_order": lesson.get("order", ""),
                        "lesson_title": lesson.get("titleEn", ""), "lesson_kind": lesson.get("kind", ""),
                        "app_lesson_objectives": " | ".join(str(item) for item in lesson_objectives),
                        "app_vocabulary_targets": " | ".join(linked_vocab),
                        "app_grammar_targets": " | ".join(grammar),
                        "app_skills_present": " | ".join(exercise_types),
                        "app_activity_ids": " | ".join(linked_exercises),
                        "app_activity_types": " | ".join(exercise_types),
                        "app_component_inventory": json.dumps(components, ensure_ascii=False, sort_keys=True),
                        "coverage_status": "CANDIDATE_NOT_EDITORIALLY_VERIFIED",
                        "gap_notes": "Source page-level objectives and app-to-source equivalence require human review; this row only inventories candidate app material.",
                    })
    return rows


def main():
    rows = build_rows()
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT.open("w", encoding="utf-8-sig", newline="") as destination:
        writer = csv.DictWriter(destination, fieldnames=FIELDS, extrasaction="ignore", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
    print(f"Wrote {len(rows)} candidate lesson/unit rows to {OUTPUT.relative_to(ROOT)}; none are marked fully covered.")


if __name__ == "__main__":
    main()
