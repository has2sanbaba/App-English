#!/usr/bin/env python3
"""Check that every curriculum image key is assigned to a Canvas renderer route."""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
COMPONENTS = ROOT / "app/src/main/java/app/zabanino/kids/ui/components"


def kotlin_set(source: str, name: str) -> set[str]:
    match = re.search(rf"(?:val|private val) {re.escape(name)}(?:\s*:\s*Set<String>)?\s*=\s*setOf\((.*?)\n\s*\)", source, re.S)
    if not match:
        raise SystemExit(f"Cannot find Kotlin set {name}")
    return set(re.findall(r'"([a-z0-9_]+)"', match.group(1)))


def content_image_keys() -> set[str]:
    keys: set[str] = set()
    for path in (ROOT / "content").rglob("*.json"):
        data = json.loads(path.read_text(encoding="utf-8"))

        def visit(value: object) -> None:
            if isinstance(value, dict):
                for key, child in value.items():
                    if key in {"imageKey", "visualTag"} and isinstance(child, str) and child.strip():
                        keys.add(child.strip())
                    visit(child)
            elif isinstance(value, list):
                for child in value:
                    visit(child)

        visit(data)
    return keys


def main() -> None:
    legacy_file = (COMPONENTS / "LegacyWordIllustrationKeys.kt").read_text(encoding="utf-8")
    companion_file = (COMPONENTS / "CompanionWordIllustration.kt").read_text(encoding="utf-8")
    registry_file = (COMPONENTS / "WordIllustration.kt").read_text(encoding="utf-8")

    legacy_groups = [kotlin_set(legacy_file, f"catalog{letter}Keys") for letter in "ABCD"]
    companion_groups = [kotlin_set(companion_file, name) for name in
                        ("animal", "food", "people", "places", "objects", "actions", "concepts")]
    for label, groups in (("legacy", legacy_groups), ("companion", companion_groups)):
        seen: set[str] = set()
        duplicates: set[str] = set()
        for group in groups:
            duplicates |= seen & group
            seen |= group
        if duplicates:
            raise SystemExit(f"Overlapping {label} renderer groups: {sorted(duplicates)}")

    legacy_union = set.union(*legacy_groups)
    companion_union = set.union(*companion_groups)
    cross_duplicates = legacy_union & companion_union
    if cross_duplicates:
        raise SystemExit(f"Keys assigned to both legacy and companion renderers: {sorted(cross_duplicates)}")

    custom = kotlin_set(registry_file, "customIllustrationKeys")
    routed = set.union(*(legacy_groups + companion_groups + [custom]))
    missing = content_image_keys() - routed
    if missing:
        raise SystemExit(f"Content image keys without a renderer: {sorted(missing)}")

    print(f"Illustration coverage passed: {len(content_image_keys())} content keys; "
          f"{len(set.union(*legacy_groups))} legacy, "
          f"{len(set.union(*companion_groups))} companion, {len(custom)} custom routes; "
          "no missing keys or category overlaps.")


if __name__ == "__main__":
    main()
