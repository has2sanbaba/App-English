import json
import re
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

from companion_vocabulary_examples import EXAMPLES
from companion_pronunciation_hints import PRONUNCIATION_HINTS
from generate_bigenglish2_pack import UNITS as BIG_ENGLISH_2_UNITS, build_unit
from generate_remaining_series_packs import PACKS, make_row


PERSIAN = re.compile(r"[\u0600-\u06ff]")
PLACEHOLDER = re.compile(r"we can talk about .+ in this lesson", re.IGNORECASE)


class CompanionVocabularyExamplesTest(unittest.TestCase):
    def test_every_companion_word_has_a_contextual_english_example_and_persian_translation(self):
        rows = {"be2": BIG_ENGLISH_2_UNITS}
        rows.update({pack_id: data[2] for pack_id, data in PACKS.items()})

        for pack_id, units in rows.items():
            for number, source_row in enumerate(units, 1):
                row = source_row if pack_id == "be2" else make_row(source_row, pack_id, number)
                unit = build_unit(number, row, pack_id=pack_id)
                self.assertEqual(len(source_row[5]), len(unit["vocabulary"]))
                for vocab in unit["vocabulary"]:
                    with self.subTest(pack=pack_id, unit=number, word=vocab["wordEn"]):
                        example_en = vocab["exampleEn"].strip()
                        example_fa = vocab["exampleFa"].strip()
                        self.assertTrue(example_en)
                        self.assertTrue(example_fa)
                        self.assertRegex(example_fa, PERSIAN)
                        self.assertIsNone(PLACEHOLDER.search(example_en))
                        self.assertNotIn("یک جملهٔ تازه بساز", example_fa)
                        self.assertIn(vocab["wordEn"].casefold(), example_en.casefold())
                        self.assertNotEqual(example_en, example_fa)
                        hint = vocab["pronunciationHintFa"].strip()
                        self.assertTrue(hint)
                        self.assertRegex(hint, PERSIAN)
                        for token in hint.replace("\u200c", " ").split():
                            if PERSIAN.search(token):
                                self.assertTrue(
                                    any("\u064b" <= char <= "\u065f" for char in token) or token == "آی",
                                    f"Pronunciation hint needs vowel marks: {token}",
                                )

    def test_basketball_hint_uses_a_short_a_and_not_a_bowl_like_ending(self):
        self.assertEqual(PRONUNCIATION_HINTS["basketball"], "بَسکِتبال")
        self.assertNotIn("بُول", PRONUNCIATION_HINTS["basketball"])

    def test_pronunciation_table_covers_all_companion_vocabulary(self):
        rows = {"be2": BIG_ENGLISH_2_UNITS}
        rows.update({pack_id: data[2] for pack_id, data in PACKS.items()})
        expected = {word.casefold() for units in rows.values() for unit in units for word, *_ in unit[5]}
        self.assertEqual(expected, set(PRONUNCIATION_HINTS))

    def test_generated_assets_and_mirrors_use_the_same_sentence_translation(self):
        for folder in ["bigenglish-2", "bigenglish-3", "bigenglish-4", "bigenglish-5", "bigenglish-6",
                       "newbigfun-1", "newbigfun-2", "newbigfun-3"]:
            for number in range(1, 10):
                relative = Path("series") / folder / f"unit_{number:02d}.json"
                asset = json.loads((ROOT / "app/src/main/assets/content" / relative).read_text(encoding="utf-8"))
                mirror = json.loads((ROOT / "content" / relative).read_text(encoding="utf-8"))
                self.assertEqual(asset, mirror, str(relative))
                for vocab in asset["vocabulary"]:
                    with self.subTest(pack=folder, unit=number, word=vocab["wordEn"]):
                        self.assertIsNone(PLACEHOLDER.search(vocab["exampleEn"]))
                        self.assertRegex(vocab["exampleFa"], PERSIAN)
                        self.assertNotIn("یک جملهٔ تازه بساز", vocab["exampleFa"])
                        self.assertTrue(vocab["pronunciationHintFa"].strip(), str(relative))
                        self.assertTrue(PERSIAN.search(vocab["pronunciationHintFa"]), str(relative))


if __name__ == "__main__":
    unittest.main()
