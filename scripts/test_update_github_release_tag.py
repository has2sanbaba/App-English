"""Mocked tests for retargeting the tag behind GitHub's source archives."""

import os
import subprocess
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts" / "update_github_release_tag.sh"
OLD_SHA = "1" * 40
NEW_SHA = "2" * 40


class UpdateReleaseTagTests(unittest.TestCase):
    def run_script(self, old_sha=OLD_SHA, source_sha=NEW_SHA, tag="v3.0.0"):
        temp_dir = tempfile.TemporaryDirectory()
        self.addCleanup(temp_dir.cleanup)
        temp = Path(temp_dir.name)
        calls = temp / "calls.txt"
        fake_gh = temp / "gh"
        fake_gh.write_text(
            "#!/usr/bin/env bash\n"
            "set -euo pipefail\n"
            "printf '%s\\n' \"$*\" >> \"$GH_TEST_CALLS\"\n"
            "if [[ \"$*\" == *\"--jq .object.sha\"* ]]; then\n"
            "  [[ \"${GH_TEST_MISSING:-0}\" != 1 ]] || exit 1\n"
            "  printf '%s\\n' \"$GH_TEST_OLD_SHA\"\n"
            "fi\n",
            encoding="utf-8",
        )
        fake_gh.chmod(0o755)
        env = os.environ.copy()
        env.update(
            {
                "PATH": f"{temp}{os.pathsep}{env['PATH']}",
                "GH_TEST_CALLS": str(calls),
                "GH_TEST_OLD_SHA": old_sha,
                "GH_TOKEN": "test-token",
                "GITHUB_REPOSITORY": "owner/repo",
                "GITHUB_SHA": source_sha,
                "RELEASE_TAG": tag,
            }
        )
        completed = subprocess.run(["bash", str(SCRIPT)], env=env, text=True, capture_output=True)
        recorded = calls.read_text(encoding="utf-8").splitlines() if calls.exists() else []
        return completed, recorded

    def test_moves_existing_tag_with_force_update(self):
        completed, calls = self.run_script()
        self.assertEqual(completed.returncode, 0, completed.stderr)
        self.assertTrue(
            any("api repos/owner/repo/git/ref/tags/v3.0.0 --jq .object.sha" in call for call in calls),
            f"Expected GET to use the singular git/ref endpoint; got: {calls}",
        )
        self.assertTrue(
            any(
                "--method PATCH repos/owner/repo/git/refs/tags/v3.0.0" in call
                and f"sha={NEW_SHA}" in call
                and "force=true" in call
                for call in calls
            ),
            f"Expected PATCH to use the plural git/refs endpoint; got: {calls}",
        )

    def test_leaves_tag_unchanged_when_it_already_points_at_build(self):
        completed, calls = self.run_script(old_sha=NEW_SHA, source_sha=NEW_SHA)
        self.assertEqual(completed.returncode, 0, completed.stderr)
        self.assertFalse(any("--method PATCH" in call for call in calls))

    def test_rejects_invalid_tag_before_calling_github(self):
        completed, calls = self.run_script(tag="not-a-version")
        self.assertNotEqual(completed.returncode, 0)
        self.assertEqual(calls, [])


if __name__ == "__main__":
    unittest.main()
