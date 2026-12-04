#!/usr/bin/env python3
"""Validate release assets and prepare version-specific GitHub Release notes.

GitHub itself supplies the "Source code (zip)" and "Source code (tar.gz)" links
from the release tag. This script deliberately does not create an APK bundle ZIP.
"""

from __future__ import annotations

import argparse
import hashlib
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_ASSET_DIR = ROOT / "release_assets"
CHANGELOG = ROOT / "CHANGELOG.fa.md"
EXPECTED_ABIS = ("universal", "arm64-v8a", "armeabi-v7a", "x86", "x86_64")


def changelog_section(version: str) -> str:
    text = CHANGELOG.read_text(encoding="utf-8")
    heading = re.compile(rf"^##\s+نسخه\s+`{re.escape(version)}`(?:\s|$)", re.MULTILINE)
    match = heading.search(text)
    if not match:
        raise ValueError(
            f"CHANGELOG.fa.md has no published section for version {version}; "
            "add release notes before publishing."
        )

    following = re.search(r"^##\s+نسخه\s+`|^---\s*$", text[match.end() :], re.MULTILINE)
    end = match.end() + following.start() if following else len(text)
    section = text[match.start() : end].strip()
    if not section:
        raise ValueError(f"The changelog section for {version} is empty.")
    return section


def expected_apks(version: str, asset_dir: Path) -> list[Path]:
    paths = [asset_dir / f"zabanino-v{version}-{abi}-release.apk" for abi in EXPECTED_ABIS]
    missing = [path.name for path in paths if not path.is_file() or path.stat().st_size == 0]
    if missing:
        raise FileNotFoundError(f"Missing signed release APKs for {version}: {', '.join(missing)}")
    return paths


def prepare_release(version: str, asset_dir: Path = DEFAULT_ASSET_DIR) -> Path:
    if not re.fullmatch(r"\d+\.\d+\.\d+", version):
        raise ValueError(f"Invalid semantic app version: {version}")

    section = changelog_section(version)
    apks = expected_apks(version, asset_dir)
    checksums = asset_dir / "SHA256SUMS.txt"
    if not checksums.is_file() or checksums.stat().st_size == 0:
        raise FileNotFoundError("SHA256SUMS.txt must be generated before publishing the release.")
    declared = {}
    for line in checksums.read_text(encoding="utf-8").splitlines():
        digest, separator, name = line.partition("  ")
        if not separator or not re.fullmatch(r"[0-9a-f]{64}", digest):
            raise ValueError(f"Invalid SHA-256 manifest line: {line!r}")
        declared[name] = digest
    actual = {path.name: hashlib.sha256(path.read_bytes()).hexdigest() for path in apks}
    if declared != actual:
        raise ValueError("SHA256SUMS.txt does not exactly match the five release APKs.")

    apk_lines = "\n".join(f"- `{path.name}`" for path in apks)
    notes = (
        f"# زبانینو — Zabanino v{version}\n\n"
        f"{section}\n\n"
        "## فایل‌های انتشار\n"
        f"{apk_lines}\n"
        f"- `{checksums.name}` — بررسی SHA-256 فایل‌ها\n\n"
        "GitHub پیوندهای **Source code (zip)** و **Source code (tar.gz)** را خودکار از commit تگ انتشار می‌سازد؛ "
        "در اجرای دستی مجدد، تگ پس از انتشار فایل‌ها به commit همین build منتقل می‌شود تا آرشیوهای منبع نیز به‌روز باشند.\n\n"
        "این نسخه از طریق GitHub Releases توزیع می‌شود. برای بررسی اصالت، SHA-256 فایل APK دانلودشده را با "
        "SHA256SUMS.txt تطبیق دهید. اگر Play Protect هشدار داد، آن را دور نزنید و متن دقیق هشدار را بررسی کنید.\n"
    )
    notes_path = asset_dir / "RELEASE_NOTES.md"
    notes_path.write_text(notes, encoding="utf-8")
    return notes_path


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--version", required=True, help="App version without the leading v")
    parser.add_argument("--assets-dir", type=Path, default=DEFAULT_ASSET_DIR)
    args = parser.parse_args()

    notes = prepare_release(args.version, args.assets_dir)
    print(f"Prepared version-specific release notes: {notes}")


if __name__ == "__main__":
    main()
