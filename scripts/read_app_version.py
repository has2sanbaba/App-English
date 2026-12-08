#!/usr/bin/env python3
"""Read the canonical appVersionName from app/build.gradle.kts for CI release checks."""

from __future__ import annotations

import argparse
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_GRADLE_FILE = ROOT / "app" / "build.gradle.kts"
VERSION_DECLARATION = re.compile(
    r'^\s*val\s+appVersionName\s*=\s*"(?P<version>\d+\.\d+\.\d+)"\s*$',
    re.MULTILINE,
)


def read_app_version(gradle_file: Path = DEFAULT_GRADLE_FILE) -> str:
    text = gradle_file.read_text(encoding="utf-8")
    matches = VERSION_DECLARATION.findall(text)
    if len(matches) != 1:
        raise ValueError(
            f"Expected exactly one semantic appVersionName declaration in {gradle_file}; "
            f"found {len(matches)}."
        )
    return matches[0]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--gradle-file",
        type=Path,
        default=DEFAULT_GRADLE_FILE,
        help="Path to app/build.gradle.kts (defaults to this repository's app module).",
    )
    args = parser.parse_args()
    try:
        print(read_app_version(args.gradle_file))
    except (OSError, ValueError) as exc:
        parser.error(str(exc))


if __name__ == "__main__":
    main()
