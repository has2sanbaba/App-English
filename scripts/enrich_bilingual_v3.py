#!/usr/bin/env python3
"""
Enriches all Zabanino v3.0.0 curriculum JSON files with 100% clean, child-friendly English fields
for English UI mode (ZERO Persian script leaks anywhere across all 252 exercises and 15 JSON files!)
while preserving rich bilingual Persian + English instruction for Persian UI mode.
"""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS_CONTENT = ROOT / "app" / "src" / "main" / "assets" / "content"
PERSIAN_RE = re.compile(r"[\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF]")

UNIT_EN_META = {
    "welcome": {
        "subtitleEn": "Greetings, colors, numbers 1–10, and classroom actions",
        "phonicsTitleEn": "Letter Sounds: A, B, C, D",
        "phonicsExpEn": "Listen to the starting sounds /a/ (apple), /b/ (book), /c/ (cat), and /d/ (dog), then tap each blend card to repeat aloud.",
        "clilSumEn": "Count from 1 to 10 and identify primary colors around your classroom.",
        "cultureSumEn": "Children around the world greet new friends with a friendly smile, wave, and 'Hello!'",
        "valuesDescEn": "Greet your teacher and classmates warmly every day and listen politely when others speak.",
    },
    "unit_01": {
        "subtitleEn": "Everyday school supplies and classroom items",
        "phonicsTitleEn": "Short Vowel /a/ & Consonants p, b, c",
        "phonicsExpEn": "Practice blending crisp starting sounds like /p/ in pen and /b/ in book so reading feels easy and playful.",
        "clilSumEn": "Group classroom objects by shape, size, and how we use them for art and writing.",
        "cultureSumEn": "Around the world, students keep their pencils, crayons, and notebooks ready inside colorful school backpacks.",
        "valuesDescEn": "Take good care of your school supplies, keep your desk tidy, and share crayons with friends.",
    },
    "unit_02": {
        "subtitleEn": "Family members, people, and who is in our photos",
        "phonicsTitleEn": "Short Vowel /e/ & Sounds m, d, s",
        "phonicsExpEn": "Listen closely to gentle family sounds like /m/ in mother and /s/ in sister, then blend short CVC words.",
        "clilSumEn": "Build a simple family tree showing parents, siblings, and grandparents.",
        "cultureSumEn": "Families everywhere love celebrating special moments together and keeping memories in photo albums.",
        "valuesDescEn": "Show love, kindness, and respect to your parents, siblings, and grandparents every day.",
    },
    "unit_03": {
        "subtitleEn": "Body parts and comparing big, small, long, and short",
        "phonicsTitleEn": "Short Vowel /i/ & Sounds h, n, f",
        "phonicsExpEn": "Hear the short /i/ sound and match initial letters in body words like head, hand, nose, and fingers.",
        "clilSumEn": "Discover our five senses and see how eyes, ears, nose, hands, and mouth help us explore the world.",
        "cultureSumEn": "Kids everywhere play cheerful songs like 'Head, Shoulders, Knees and Toes' to stay active.",
        "valuesDescEn": "Keep your body healthy and strong by washing your hands, resting well, and exercising daily.",
    },
    "unit_04": {
        "subtitleEn": "Clothes we wear in every season plus new and old",
        "phonicsTitleEn": "Short Vowel /o/ & Digraph sh",
        "phonicsExpEn": "Listen to the cozy /sh/ sound in shirt, shoes, and shorts and blend short /o/ words aloud.",
        "clilSumEn": "Choose the right clothing for sunny, rainy, and snowy weather around the year.",
        "cultureSumEn": "People in different countries wear colorful hats, scarves, and outfits inspired by their climate and traditions.",
        "valuesDescEn": "Fold your clothes neatly, put your shoes away, and help choose what to wear each morning.",
    },
    "unit_05": {
        "subtitleEn": "Rooms in our home, furniture, and where things are",
        "phonicsTitleEn": "Short Vowel /u/ & Digraph ch",
        "phonicsExpEn": "Blend the cheerful /ch/ sound in chair and couch together with short /u/ words.",
        "clilSumEn": "Read a simple home floor plan and describe locations using in, on, and under.",
        "cultureSumEn": "Homes around the world come in many shapes — apartments, cottages, and courtyard houses — all filled with warmth.",
        "valuesDescEn": "Put your toys back in the toy box and help keep every room in your home clean and cozy.",
    },
    "unit_06": {
        "subtitleEn": "Farm and pond animals and what they are doing",
        "phonicsTitleEn": "Blends fr, fl, sw & Animal Sounds",
        "phonicsExpEn": "Practice smooth two-letter blends like /fr/ in frog, /fl/ in flying, and /sw/ in swimming.",
        "clilSumEn": "Sort animals by where they live (land or water) and how they move (flying, swimming, or walking).",
        "cultureSumEn": "Children everywhere enjoy visiting farms and nature parks to learn how animals live and eat.",
        "valuesDescEn": "Be gentle and kind to all animals, big and small, and protect their natural habitats.",
    },
    "unit_07": {
        "subtitleEn": "Healthy foods, fruits, drinks, and days of the week",
        "phonicsTitleEn": "Long /a/ & Food Words",
        "phonicsExpEn": "Hear the difference between short /a/ (apple, salad) and long /a/ (cake, grapes) by tapping each card.",
        "clilSumEn": "Build a balanced, colorful plate with fruits, vegetables, milk, and wholesome meals.",
        "cultureSumEn": "Families around the world share delicious local meals and fresh fruits together around the table.",
        "valuesDescEn": "Eat nutritious foods, say 'please' and 'thank you' at mealtime, and avoid wasting food.",
    },
    "unit_08": {
        "subtitleEn": "Favorite toys and asking where things are",
        "phonicsTitleEn": "Blends tr, pl, bl, sk",
        "phonicsExpEn": "Blend playful toy words like train (/tr/), plane (/pl/), blocks (/bl/), and skates (/sk/).",
        "clilSumEn": "Notice how toys move — wheels roll on cars and bikes, while wings glide on toy planes.",
        "cultureSumEn": "Kids everywhere love building towers with blocks, riding bikes, and inventing stories with puppets.",
        "valuesDescEn": "Share your toys happily with friends and take turns so everyone enjoys playtime.",
    },
    "unit_09": {
        "subtitleEn": "Fun outdoor activities, sports, and Rock-Paper-Scissors",
        "phonicsTitleEn": "Action Ending -ing",
        "phonicsExpEn": "Listen to the ringing /-ing/ ending in jumping, running, singing, and dancing.",
        "clilSumEn": "Stay active outdoors and observe how movement keeps our heart and muscles energetic.",
        "cultureSumEn": "Games like Rock-Paper-Scissors, jump rope, and tag are played by children in almost every country!",
        "valuesDescEn": "Play fairly, cheer for your teammates, and stay smiling whether you win or lose.",
    },
}

LESSON_KIND_INST_EN = {
    "VOCABULARY": "Tap each illustrated card to hear American English pronunciation and practice saying the word aloud.",
    "GRAMMAR": "Study the sentence pattern with Zino, listen to the examples, and try making your own sentence.",
    "DIALOGUE": "Listen to the friendly conversation line by line, then practice speaking both roles aloud.",
    "PHONICS": "Blend each letter sound step by step and repeat every word clearly.",
    "STORY": "Read and listen to Zino's mini story panel by panel to see new words in action.",
    "PRACTICE": "Put everything you learned into practice with fun interactive challenges!",
}


def clean_brand(text: str) -> str:
    return (
        text.replace("JoyWord Kids", "Zabanino")
        .replace("JoyWord", "Zabanino")
        .replace("شادزبان", "زبانینو")
        .replace("پیپو", "زینو")
        .replace("Pipo", "Zino")
    )


def enrich_exercise(ex: dict, unit_vocab: list[dict], vocab_by_id: dict[str, dict], vocab_by_word: dict[str, dict]):
    ex["promptFa"] = clean_brand(ex.get("promptFa", ""))
    ex["promptEn"] = clean_brand(ex.get("promptEn", ""))
    ex["explanationFa"] = clean_brand(ex.get("explanationFa", ""))
    if ex.get("hintFa"):
        ex["hintFa"] = clean_brand(ex["hintFa"])

    ex_type = ex.get("type", "")
    # Resolve target vocab item
    target_v = None
    if ex.get("targetVocabId") and ex["targetVocabId"] in vocab_by_id:
        target_v = vocab_by_id[ex["targetVocabId"]]
    else:
        cand = (ex.get("correctAnswer") or "").strip().lower()
        if cand in vocab_by_word:
            target_v = vocab_by_word[cand]
        else:
            m = re.search(r"['\"]([^'\"]+)['\"]", ex.get("promptEn", ""))
            if m and m.group(1).strip().lower() in vocab_by_word:
                target_v = vocab_by_word[m.group(1).strip().lower()]

    # Guarantee an imageKey whenever we know the target word and exercise benefits from visual clue
    if not ex.get("imageKey") and target_v and target_v.get("imageKey"):
        if ex_type in ("MULTIPLE_CHOICE", "PICTURE_MATCHING", "SPELLING_PRACTICE", "WORD_ORDERING", "QUICK_QUIZ", "INTERACTIVE_STORY", "TRUE_OR_FALSE"):
            ex["imageKey"] = target_v["imageKey"]

    # Ensure every pair in matching exercises has an imageKey when matching vocab
    for pair in ex.get("pairs", []):
        if not pair.get("imageKey"):
            pv = vocab_by_word.get(pair.get("left", "").strip().lower())
            if pv and pv.get("imageKey"):
                pair["imageKey"] = pv["imageKey"]

    opts = ex.get("options", [])
    has_persian_opts = any(PERSIAN_RE.search(o) for o in opts) or PERSIAN_RE.search(ex.get("correctAnswer", ""))
    is_pair_type = ex_type in ("WORD_MATCHING", "MEMORY_CARDS", "DRAG_AND_DROP") or ("=" in ex.get("correctAnswer", "") and "|" in ex.get("correctAnswer", ""))

    # 1. Handle the 19 Persian-option multiple choice questions
    if has_persian_opts and not is_pair_type and target_v is not None:
        correct_word = target_v["wordEn"]
        distractors = [v["wordEn"] for v in unit_vocab if v["wordEn"].lower() != correct_word.lower()]
        if len(distractors) < 3:
            for v in vocab_by_id.values():
                if v["wordEn"].lower() != correct_word.lower() and v["wordEn"] not in distractors:
                    distractors.append(v["wordEn"])
                if len(distractors) >= 3:
                    break
        en_opts = [correct_word] + distractors[:3]
        shift = sum(ord(ch) for ch in ex["id"]) % len(en_opts)
        en_opts = en_opts[shift:] + en_opts[:shift]
        ex["promptEnOnly"] = "Look closely at the picture and choose the matching English word!"
        ex["optionsEn"] = en_opts
        ex["correctAnswerEn"] = correct_word
        if target_v.get("imageKey"):
            ex["imageKey"] = target_v["imageKey"]

    # 2. Clean any Persian text inside promptEn -> store clean English-only version in promptEnOnly
    prompt_en = ex.get("promptEn", "")
    if PERSIAN_RE.search(prompt_en):
        if ex_type == "TRUE_OR_FALSE":
            word_m = re.search(r'"([^"]+)"', prompt_en)
            shown_word = word_m.group(1) if word_m else (target_v["wordEn"] if target_v else "this word")
            # For False statements in English mode, show a picture of a DIFFERENT word from the unit!
            if ex.get("correctAnswer", "").lower() == "false" and target_v is not None:
                alt = next((v for v in unit_vocab if v["wordEn"].lower() != target_v["wordEn"].lower() and v.get("imageKey")), None)
                if alt:
                    ex["imageKey"] = alt["imageKey"]
            elif target_v and target_v.get("imageKey"):
                ex["imageKey"] = target_v["imageKey"]
            ex["promptEnOnly"] = f'Look at the picture! True or False: This picture shows "{shown_word}".'
        elif ex_type == "WORD_PUZZLE":
            ans = ex.get("correctAnswer", "")
            spaced = " - ".join(list(ans.replace(" ", "")))
            ex["promptEnOnly"] = f"Phonics Puzzle: Blend these letter sounds ({spaced}) to build the English word!"
        elif ex_type == "SPELLING_PRACTICE":
            ex["promptEnOnly"] = "Look at the picture and spell the English word carefully!"
        elif ex_type == "WORD_ORDERING":
            ex["promptEnOnly"] = "Look at the picture and arrange the letters in the right order!"
        elif ex_type == "INTERACTIVE_STORY":
            # Strip parenthetical Persian clue at end
            cleaned = re.sub(r"\s*\([^)]*[\u0600-\u06FF][^)]*\)\s*", " ", prompt_en).strip()
            ex["promptEnOnly"] = f"{cleaned} Look at the picture to decide!"
        elif ex_type == "QUICK_QUIZ":
            ex["promptEnOnly"] = "Quick Quiz: Look at the picture — which English word matches it?"
        else:
            cleaned = re.sub(r"['\"][^'\"]*[\u0600-\u06FF][^'\"]*['\"]", "this picture", prompt_en)
            cleaned = PERSIAN_RE.sub("", cleaned).strip()
            ex["promptEnOnly"] = cleaned or "Look at the picture and choose the best English answer!"

    # Ensure promptEn itself NEVER retains raw Persian if someone reads promptEn directly
    if ex.get("promptEnOnly"):
        ex["promptEn"] = ex["promptEnOnly"]

    # 3. Clean English hint (hintEn) — 100% English!
    ans_for_en = ex.get("correctAnswerEn") or ex.get("correctAnswer", "")
    if is_pair_type:
        ex["hintEn"] = "Match one pair at a time — start with the picture and word you know best!"
    elif ex_type == "SPELLING_PRACTICE":
        first = ans_for_en[:1].upper()
        last = ans_for_en[-1:].upper() if len(ans_for_en) > 1 else ""
        ex["hintEn"] = f"Starts with '{first}', ends with '{last}', and has {len(ans_for_en)} letters."
    elif ex_type == "WORD_ORDERING":
        first = ans_for_en[:1].upper()
        ex["hintEn"] = f"Start with the letter '{first}' and sound out the word step by step!"
    elif ex_type == "SENTENCE_BUILDER":
        words = ans_for_en.split()
        first_two = " ".join(words[:2]) if len(words) >= 2 else ans_for_en
        ex["hintEn"] = f'Begin the sentence with "{first_two} ..." and check each word.'
    elif ex_type == "LISTENING_QUIZ":
        ex["hintEn"] = f"Tap Listen again carefully — the answer starts with '{ans_for_en[:1].upper()}'."
    elif ex_type == "TRUE_OR_FALSE":
        ex["hintEn"] = "Compare the word in quotes with the picture carefully before choosing True or False."
    elif ex_type == "ODD_ONE_OUT":
        ex["hintEn"] = "Three choices belong to the exact same topic group — find the one that is different!"
    elif ex_type in ("FILL_IN_BLANKS", "DIALOGUE_COMPLETION"):
        ex["hintEn"] = f"Read the full sentence aloud — the missing part starts with '{ans_for_en[:1].upper()}'."
    elif ex_type == "WORD_PUZZLE":
        ex["hintEn"] = f"Say each sound slowly out loud — the blended word has {len(ans_for_en)} letters and starts with '{ans_for_en[:1].upper()}'."
    elif target_v and target_v.get("exampleEn"):
        blanked = target_v["exampleEn"].replace(target_v["wordEn"], "___").replace(target_v["wordEn"].capitalize(), "___")
        ex["hintEn"] = f'Clue: Fits "{blanked}" (starts with "{ans_for_en[:1].upper()}").'
    else:
        ex["hintEn"] = f"Look closely at the picture — the right answer starts with '{ans_for_en[:1].upper()}'."

    # 4. Clean pedagogical English explanation (explanationEn) — 100% English!
    if is_pair_type:
        words_list = ", ".join(p.get("left", "") for p in ex.get("pairs", []) if p.get("left"))
        ex["explanationEn"] = f"Well done! You matched all pairs accurately ({words_list})." if words_list else "Awesome! You matched all pairs accurately!"
    elif target_v:
        example_part = f' Example: "{target_v["exampleEn"]}"' if target_v.get("exampleEn") else ""
        ex["explanationEn"] = f'Great job! The right answer is "{ans_for_en}".{example_part}'
    elif ex_type == "ODD_ONE_OUT":
        ex["explanationEn"] = f'"{ans_for_en}" is the odd one out because the other choices belong to a different group.'
    elif ex_type == "TRUE_OR_FALSE":
        ex["explanationEn"] = f"The correct answer is {ans_for_en}. Great eye for detail!"
    else:
        ex["explanationEn"] = f'The correct answer is "{ans_for_en}". Say it aloud once more to lock it in!'


def main():
    all_vocab_by_id: dict[str, dict] = {}
    all_vocab_by_word: dict[str, dict] = {}
    unit_files = ["welcome.json"] + [f"unit_0{i}.json" for i in range(1, 10)]
    for uf in unit_files:
        u = json.loads((ASSETS_CONTENT / uf).read_text(encoding="utf-8"))
        for v in u.get("vocabulary", []):
            all_vocab_by_id[v["id"]] = v
            all_vocab_by_word[v["wordEn"].strip().lower()] = v

    manifest_path = ASSETS_CONTENT / "manifest.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    manifest["schemaVersion"] = 3
    manifest["appBrand"] = "Zabanino"
    manifest["appBrandFa"] = "زبانینو"
    manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    for uf in unit_files:
        path = ASSETS_CONTENT / uf
        data = json.loads(path.read_text(encoding="utf-8"))
        uid = data["id"]
        meta = UNIT_EN_META[uid]
        data["subtitleEn"] = meta["subtitleEn"]
        data["subtitleFa"] = clean_brand(data.get("subtitleFa", ""))

        if "phonics" in data:
            data["phonics"]["titleEn"] = meta["phonicsTitleEn"]
            data["phonics"]["explanationEn"] = meta["phonicsExpEn"]
            data["phonics"]["explanationFa"] = clean_brand(data["phonics"].get("explanationFa", ""))
        if "clil" in data:
            data["clil"]["summaryEn"] = meta["clilSumEn"]
            data["clil"]["summaryFa"] = clean_brand(data["clil"].get("summaryFa", ""))
        if "culture" in data:
            data["culture"]["summaryEn"] = meta["cultureSumEn"]
            data["culture"]["summaryFa"] = clean_brand(data["culture"].get("summaryFa", ""))
        if "values" in data:
            data["values"]["descriptionEn"] = meta["valuesDescEn"]
            data["values"]["descriptionFa"] = clean_brand(data["values"].get("descriptionFa", ""))
        if "story" in data:
            data["story"]["titleEn"] = clean_brand(data["story"].get("titleEn", ""))
            data["story"]["titleFa"] = clean_brand(data["story"].get("titleFa", ""))
            for panel in data["story"].get("panels", []):
                panel["en"] = clean_brand(panel.get("en", ""))
                panel["fa"] = clean_brand(panel.get("fa", ""))

        for lesson in data.get("lessons", []):
            kind = lesson.get("kind", "PRACTICE")
            lesson["instructionEn"] = LESSON_KIND_INST_EN.get(kind, LESSON_KIND_INST_EN["PRACTICE"])
            lesson["instructionFa"] = clean_brand(lesson.get("instructionFa", ""))

        for ex in data.get("exercises", []):
            enrich_exercise(ex, data.get("vocabulary", []), all_vocab_by_id, all_vocab_by_word)

        path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        folder_name = uf[:-5].replace("_", "-")
        mirror = ROOT / "content" / folder_name / uf
        if mirror.parent.exists():
            mirror.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    for cp in ["checkpoint_01.json", "checkpoint_02.json", "checkpoint_03.json"]:
        path = ASSETS_CONTENT / cp
        data = json.loads(path.read_text(encoding="utf-8"))
        cov_vocab = [v for v in all_vocab_by_id.values() if v["unitId"] in data.get("coveredUnitIds", [])]
        for ex in data.get("exercises", []):
            enrich_exercise(ex, cov_vocab, all_vocab_by_id, all_vocab_by_word)
        path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        folder_name = cp[:-5].replace("_", "-")
        mirror = ROOT / "content" / folder_name / cp
        if mirror.parent.exists():
            mirror.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    st_path = ASSETS_CONTENT / "starters.json"
    st = json.loads(st_path.read_text(encoding="utf-8"))
    st["disclaimerFa"] = clean_brand(st.get("disclaimerFa", ""))
    st["disclaimerEn"] = "Independent Pre-A1 Starters practice simulator created for Zabanino — not affiliated with or endorsed by Cambridge Assessment English."
    paper_desc_en = {
        "starters_listening": "Listen carefully to American English clips and choose the right word or picture.",
        "starters_reading_writing": "Read short sentences, inspect illustrations, and practice accurate Pre-A1 spelling.",
        "starters_full_mock": "Full combined Pre-A1 Starters mini-mock covering listening, pictures, reading, and spelling.",
    }
    for paper in st.get("papers", []):
        paper["descriptionFa"] = clean_brand(paper.get("descriptionFa", ""))
        paper["descriptionEn"] = paper_desc_en.get(paper["id"], "Pre-A1 Starters interactive practice test.")
        for ex in paper.get("exercises", []):
            enrich_exercise(ex, list(all_vocab_by_id.values()), all_vocab_by_id, all_vocab_by_word)
    st_path.write_text(json.dumps(st, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    mirror_st = ROOT / "content" / "starters" / "starters.json"
    if mirror_st.parent.exists():
        mirror_st.write_text(json.dumps(st, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    cu_path = ASSETS_CONTENT / "cutouts.json"
    cu = json.loads(cu_path.read_text(encoding="utf-8"))
    cu["descriptionFa"] = clean_brand(cu.get("descriptionFa", ""))
    cu["descriptionEn"] = "Original print-ready A4 flashcards, bingo boards, paper puppets, and adventure board games for hands-on learning at home or school."
    item_desc_en = {
        "cutout_classroom": "8 cut-out illustrated flashcards covering core classroom supplies.",
        "cutout_family": "Family member cards for speaking games and simple introductions.",
        "cutout_clothes": "Mix-and-match seasonal clothing cards for dress-up vocabulary practice.",
        "cutout_animals": "Playable 3×3 farm & pond animals Bingo sheets for family game night.",
        "cutout_food": "Healthy foods, fruits, and snacks flashcards with daily menu practice.",
        "cutout_toys": "Fun cut-out paper puppets & toy cards for dialogue role-play.",
        "cutout_board_game": "Full A4 Zabanino Adventure Board Game reviewing all 10 units!",
    }
    for item in cu.get("items", []):
        item["titleEn"] = clean_brand(item.get("titleEn", ""))
        item["titleFa"] = clean_brand(item.get("titleFa", ""))
        item["descriptionFa"] = clean_brand(item.get("descriptionFa", ""))
        item["descriptionEn"] = item_desc_en.get(item["id"], "Print-ready A4 hands-on English activity sheet.")
    cu_path.write_text(json.dumps(cu, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    mirror_cu = ROOT / "content" / "cutouts" / "cutouts.json"
    if mirror_cu.parent.exists():
        mirror_cu.write_text(json.dumps(cu, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    # Strict validation: ZERO Persian characters in ANY English field across all 15 files!
    leaks = []
    en_fields = ("titleEn", "subtitleEn", "promptEn", "promptEnOnly", "hintEn", "explanationEn", "descriptionEn", "summaryEn", "disclaimerEn", "instructionEn", "correctAnswerEn")
    for jf in sorted(ASSETS_CONTENT.glob("*.json")):
        obj = json.loads(jf.read_text(encoding="utf-8"))
        def walk(node, loc):
            if isinstance(node, dict):
                for k, v in node.items():
                    if k in en_fields and isinstance(v, str) and PERSIAN_RE.search(v):
                        leaks.append(f"{jf.name}:{loc}.{k} = {v}")
                    elif k == "optionsEn" and isinstance(v, list):
                        for i, opt in enumerate(v):
                            if PERSIAN_RE.search(str(opt)):
                                leaks.append(f"{jf.name}:{loc}.optionsEn[{i}] = {opt}")
                    else:
                        walk(v, f"{loc}.{k}")
            elif isinstance(node, list):
                for i, el in enumerate(node):
                    walk(el, f"{loc}[{i}]")
        walk(obj, "$")

    if leaks:
        raise SystemExit("PERSIAN LEAKS IN ENGLISH FIELDS:\n" + "\n".join(leaks))
    print("SUCCESS: All 15 JSON files + mirrors enriched for Zabanino v3.0.0 — ZERO Persian leaks across ALL English fields!")


if __name__ == "__main__":
    main()
