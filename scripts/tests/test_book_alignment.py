import json
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from book_alignment import get_book_alignment


class NewBigFunStudentBookPageMapTest(unittest.TestCase):
    def test_bundled_level_two_and_three_units_record_verified_starts(self):
        starts = (1, 15, 29, 43, 57, 71, 85, 99, 113)
        for pack_id in ("newbigfun-2", "newbigfun-3"):
            for unit_number, page in enumerate(starts, 1):
                with self.subTest(pack_id=pack_id, unit=unit_number):
                    path = ROOT / "app/src/main/assets/content/series" / pack_id / f"unit_{unit_number:02d}.json"
                    unit = json.loads(path.read_text(encoding="utf-8"))
                    self.assertEqual(f"p. {page}", unit["bookPagesRef"])
                    self.assertEqual(f"p. {page}", unit["bookAlignment"]["studentBookPages"])
                    self.assertEqual("VERIFIED", unit["bookAlignment"]["studentBookPageStatus"])

    def test_levels_two_and_three_use_contents_page_verified_unit_starts(self):
        starts = (1, 15, 29, 43, 57, 71, 85, 99, 113)
        for pack_id in ("nbf2", "nbf3"):
            with self.subTest(pack_id=pack_id):
                for unit_number, page in enumerate(starts, 1):
                    with self.subTest(unit=unit_number):
                        alignment = get_book_alignment(pack_id, unit_number)
                        self.assertEqual(f"p. {page}", alignment["studentBookPages"])
                        self.assertEqual("VERIFIED", alignment["studentBookPageStatus"])
                        self.assertEqual("", alignment["workbookPages"])
                        self.assertEqual("PENDING_VERIFICATION", alignment["workbookPageStatus"])


if __name__ == "__main__":
    unittest.main()
