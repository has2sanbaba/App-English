import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))

import generate_offline_audio


class OfflineAudioSeriesDiscoveryTest(unittest.TestCase):
    def test_collects_speech_targets_from_nested_series_packs(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            content_root = Path(temporary_directory)
            series_unit = content_root / "series" / "bigenglish-3" / "unit_01.json"
            series_unit.parent.mkdir(parents=True)
            series_unit.write_text(
                json.dumps(
                    {
                        "vocabulary": [
                            {
                                "audioAsset": "word_nested.ogg",
                                "wordEn": "curious fox",
                            }
                        ]
                    }
                ),
                encoding="utf-8",
            )
            with patch.object(generate_offline_audio, "CONTENT_DIR", content_root):
                targets = generate_offline_audio.collect_speech_targets()

        self.assertEqual("curious fox", targets.get("word_nested.ogg"))


if __name__ == "__main__":
    unittest.main()
