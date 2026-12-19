"""Unit tests for release asset validation and notes preparation."""

import hashlib
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import prepare_github_release as release
from read_app_version import read_app_version


class PrepareReleaseTests(unittest.TestCase):
    def setUp(self):
        self.temp_dir = tempfile.TemporaryDirectory()
        self.assets = Path(self.temp_dir.name)
        self.version = "3.0.0"
        self.apks = []
        for abi in release.EXPECTED_ABIS:
            apk = self.assets / f"zabanino-v{self.version}-{abi}-release.apk"
            apk.write_bytes(f"synthetic test apk: {abi}".encode())
            self.apks.append(apk)
        manifest = "".join(
            f"{hashlib.sha256(apk.read_bytes()).hexdigest()}  {apk.name}\n"
            for apk in self.apks
        )
        (self.assets / "SHA256SUMS.txt").write_text(manifest, encoding="utf-8")
        self.changelog = self.assets / "CHANGELOG.fa.md"
        self.changelog.write_text(
            "## تغییرات بررسی‌شده (منتشرنشده)\n- Next version\n\n"
            "## نسخه `3.0.0` (2026-11-29)\n- Tested release note\n\n---\n",
            encoding="utf-8",
        )
        self.patch_changelog = patch.object(release, "CHANGELOG", self.changelog)
        self.patch_changelog.start()
        self.addCleanup(self.patch_changelog.stop)
        self.addCleanup(self.temp_dir.cleanup)

    def test_apk_archive_base_and_android_version_share_one_source(self):
        gradle = (release.ROOT / "app" / "build.gradle.kts").read_text(encoding="utf-8")
        self.assertRegex(gradle, r'val appVersionName = "[0-9]+\.[0-9]+\.[0-9]+"')
        self.assertIn('archivesName.set("zabanino-v$appVersionName")', gradle)
        self.assertIn('versionName = appVersionName', gradle)
        self.assertRegex(gradle, r'versionCode = 5')
        self.assertEqual("1.0.0", read_app_version())
        workflow = (release.ROOT / ".github" / "workflows" / "android-release.yml").read_text(encoding="utf-8")
        self.assertIn("APP_VERSION=$(python3 scripts/read_app_version.py)", workflow)

    def test_app_version_reader_requires_exactly_one_semver_declaration(self):
        gradle_file = self.assets / "app.gradle.kts"
        gradle_file.write_text('val appVersionName = "2.4.1"\n', encoding="utf-8")
        self.assertEqual("2.4.1", read_app_version(gradle_file))

        gradle_file.write_text('val appVersionName = "2.4.1"\nval appVersionName = "2.4.2"\n', encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "found 2"):
            read_app_version(gradle_file)

        gradle_file.write_text('val appVersionName = "2.4"\n', encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "found 0"):
            read_app_version(gradle_file)

    def test_notes_match_version_and_describe_only_github_release_assets(self):
        notes = release.prepare_release(self.version, self.assets)
        body = notes.read_text(encoding="utf-8")
        self.assertIn("## نسخه `3.0.0`", body)
        self.assertIn("Tested release note", body)
        for apk in self.apks:
            self.assertIn(apk.name, body)
        self.assertIn("SHA256SUMS.txt", body)
        self.assertIn("Source code (zip)", body)
        self.assertNotIn("android-apks.zip", body)
        self.assertFalse((self.assets / "zabanino-v3.0.0-android-apks.zip").exists())

    def test_rejects_checksum_manifest_that_does_not_match_artifacts(self):
        (self.assets / "SHA256SUMS.txt").write_text("0" * 64 + "  wrong.apk\n", encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "does not exactly match"):
            release.prepare_release(self.version, self.assets)

    def test_rejects_version_without_changelog_section(self):
        with self.assertRaisesRegex(ValueError, "no published section"):
            release.prepare_release("3.0.1", self.assets)

    def test_rejects_non_semver_version(self):
        with self.assertRaisesRegex(ValueError, "Invalid semantic app version"):
            release.prepare_release("v3.0.0", self.assets)


if __name__ == "__main__":
    unittest.main()
