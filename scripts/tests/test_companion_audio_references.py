import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

from generate_bigenglish2_pack import build_unit
from generate_remaining_series_packs import PACKS, make_row
import generate_offline_audio


class CompanionAudioReferenceTest(unittest.TestCase):
    def test_generated_companion_unit_has_audio_for_vocabulary_dialogue_and_story(self):
        unit = build_unit(1, make_row(PACKS["nbf1"][2][0], "nbf1", 1), pack_id="nbf1")
        audio_paths = []
        audio_paths.extend(item.get("audioAsset") for item in unit["vocabulary"])
        audio_paths.extend(item.get("exampleAudioAsset") for item in unit["vocabulary"])
        audio_paths.extend(line.get("audioAsset") for dialog in unit["dialogues"] for line in dialog["lines"])
        audio_paths.extend(panel.get("audioAsset") for panel in unit["story"]["panels"])

        self.assertTrue(audio_paths)
        self.assertTrue(all(path and path.endswith(".ogg") for path in audio_paths))
        self.assertEqual(len(audio_paths), len(set(audio_paths)))

    def test_offline_audio_collector_discovers_generated_companion_unit_assets(self):
        unit = build_unit(1, make_row(PACKS["be3"][2][0], "be3", 1), pack_id="be3")
        with tempfile.TemporaryDirectory() as temporary_directory:
            content_root = Path(temporary_directory)
            path = content_root / "series" / "bigenglish-3" / "unit_01.json"
            path.parent.mkdir(parents=True)
            path.write_text(json.dumps(unit), encoding="utf-8")
            with patch.object(generate_offline_audio, "CONTENT_DIR", content_root):
                targets = generate_offline_audio.collect_speech_targets()

        referenced = {
            Path(item[key]).name
            for item in unit["vocabulary"]
            for key in ("audioAsset", "exampleAudioAsset")
            if item.get(key)
        }
        self.assertTrue(referenced)
        self.assertTrue(referenced.issubset(targets))


if __name__ == "__main__":
    unittest.main()
