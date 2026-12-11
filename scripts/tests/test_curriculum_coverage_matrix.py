import csv
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MATRIX = ROOT / "docs" / "curriculum-coverage-matrix.csv"


class CurriculumCoverageMatrixTest(unittest.TestCase):
    def test_matrix_lists_every_current_app_lesson_and_marks_unverified_mapping(self):
        self.assertTrue(MATRIX.is_file(), "Generate the auditable curriculum coverage matrix")
        with MATRIX.open(encoding="utf-8-sig", newline="") as source:
            rows = list(csv.DictReader(source))

        self.assertEqual(276, len(rows))
        self.assertEqual(276, len({row["lesson_id"] for row in rows if row["lesson_id"]}))
        self.assertTrue(all(row["coverage_status"] == "CANDIDATE_NOT_EDITORIALLY_VERIFIED" for row in rows))
        self.assertTrue(any(row["series_id"] == "newbigfun" for row in rows))
        self.assertTrue(any(row["series_id"] == "bigenglish" and row["level_number"] == "6" for row in rows))


if __name__ == "__main__":
    unittest.main()
