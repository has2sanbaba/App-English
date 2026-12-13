"""Prevent feedback text boxes from inviting accidental disclosure of child identifiers."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCREEN = ROOT / "app/src/main/java/app/zabanino/kids/ui/features/settings/FeedbackAndUpdateScreens.kt"


class FeedbackPrivacyWarningTest(unittest.TestCase):
    def test_submission_form_warns_against_child_identifiers_in_both_languages(self):
        source = SCREEN.read_text(encoding="utf-8")
        persian = "برای حفظ حریم خصوصی، نام کودک یا اطلاعات شناسایی‌کننده را در متن گزارش ننویسید."
        english = "To protect privacy, do not include a child's name or other identifying information in your report."
        self.assertIn(persian, source)
        self.assertIn(english, source)
        self.assertLess(source.index(persian), source.index('text = if (isSending) tr("در حال ارسال..."'))


if __name__ == "__main__":
    unittest.main()
