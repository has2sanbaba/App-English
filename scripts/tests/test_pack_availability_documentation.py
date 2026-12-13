"""Keep user-facing availability claims consistent with the checked-in series catalog."""
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CATALOG = ROOT / "app/src/main/assets/content/series_catalog.json"


class PackAvailabilityDocumentationTest(unittest.TestCase):
    def test_readmes_describe_all_bundled_packs_without_claiming_verified_book_coverage(self):
        catalog = json.loads(CATALOG.read_text(encoding="utf-8"))
        available = [
            level
            for series in catalog["series"]
            for level in series["levels"]
            if level["packStatus"] == "CURRENT_APP_PACK"
        ]
        self.assertEqual(9, len(available))
        self.assertTrue(all(level["currentContentManifest"] for level in available))

        for name in ("README.md", "README.fa.md"):
            text = (ROOT / name).read_text(encoding="utf-8").lower()
            if name == "README.md":
                self.assertNotIn("only the existing level 1 curriculum pack is open", text)
            else:
                self.assertNotIn("فقط بستهٔ آموزشی موجود سطح ۱ باز است", text)
            self.assertTrue(
                "9" in text or "۹" in text,
                f"{name} should state that nine original practice packs are bundled",
            )
            self.assertIn("pending_verification", text, f"{name} must retain the verification caveat")


if __name__ == "__main__":
    unittest.main()
