#!/usr/bin/env python3
"""
Builds and strictly validates the complete Zabanino (زبانینو)
curriculum JSON dataset aligned with Big English 1 — Second Edition (ISBN 9781292202907).

All texts, stories, dialogues, songs/chants, and exercises are 100% ORIGINAL
learning companion material created to teach the verified syllabus objectives
without copying copyrighted Pearson or Cambridge text.
"""

import hashlib
import json
import os
import random
import sys
from pathlib import Path
from book_alignment import get_book_alignment, get_lesson_self_check

ROOT = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets" / "content"
CONTENT_MIRROR_DIR = ROOT / "content"

VALID_EXERCISE_TYPES = {
    "MULTIPLE_CHOICE",
    "PICTURE_MATCHING",
    "WORD_MATCHING",
    "FILL_IN_BLANKS",
    "SENTENCE_BUILDER",
    "WORD_ORDERING",
    "SPELLING_PRACTICE",
    "LISTENING_QUIZ",
    "TRUE_OR_FALSE",
    "ODD_ONE_OUT",
    "MEMORY_CARDS",
    "DRAG_AND_DROP",
    "WORD_PUZZLE",
    "DIALOGUE_COMPLETION",
    "PICTURE_DESCRIPTION",
    "INTERACTIVE_STORY",
    "DICTATION",
    "QUICK_QUIZ",
    "CHALLENGE_MODE",
}

ALL_GAME_IDS = [
    "word_quest",
    "memory_match",
    "picture_detective",
    "listen_and_catch",
    "sentence_builder",
    "spelling_race",
    "vocab_bingo",
    "mystery_box",
    "dialogue_theater",
    "unit_challenge",
]


def slug(text: str) -> str:
    return (
        text.lower()
        .replace("'", "")
        .replace("-", "_")
        .replace(" ", "_")
        .replace("/", "_")
        .replace("!", "")
        .replace("?", "")
    )


def deterministic_shuffle(items, seed_key: str):
    res = list(items)
    if len(res) <= 1:
        return res
    digest = hashlib.sha256(seed_key.encode("utf-8")).digest()
    rng = random.Random(int.from_bytes(digest[:8], "big"))
    rng.shuffle(res)
    return res


def scramble_tiles(items, seed_key: str):
    """Deterministically scrambles letter/word tiles so the order is never already solved."""
    orig = list(items)
    if len(orig) <= 1:
        return orig
    for attempt in range(8):
        cand = deterministic_shuffle(orig, f"{seed_key}#{attempt}")
        if cand != orig:
            return cand
    return list(reversed(orig))


# Fully vowel-marked Persian phonetic hints for English words where the original
# spelling left one or more syllables ambiguous to beginning readers. Keep this
# canonical map in the content generator so both shipped JSON and public mirrors match.
PRONUNCIATION_HINT_OVERRIDES = {
    "book": "بُک",
    "marker": "مارکِر",
    "blue": "بِلُو",
    "green": "گِرین",
    "me": "مِی",
    "photo album": "فُوتُو آلبُوم",
    "boy": "بُوی",
    "eye": "آی",
    "mouth": "مَاوْث",
    "arm": "آرْم",
    "foot": "فُت",
    "big": "بِگ",
    "small": "اِسْمَال",
    "long": "لَانگ",
    "short": "شُورْت",
    "t-shirt": "تِی‌شِرت",
    "blouse": "بْلاوْز",
    "shorts": "شُورْتْس",
    "shoes": "شُوز",
    "boots": "بُوتْس",
    "gloves": "گْلاوْز",
    "new": "نِیو",
    "brushing my teeth": "بْرَشینگ مَای تِیث",
    "combing my hair": "کُومینگ مَای هِیر",
    "drawing": "دْراوینگ",
    "drinking": "دْرینکینگ",
    "eating": "اِیتینگ",
    "making lunch": "مِیکینگ لَنْچ",
    "reading": "رِیدینگ",
    "taking a bath": "تِیکینگ اِ بَث",
    "talking on the phone": "تُاکینگ اَنْ دِ فُون",
    "washing": "وَشینگ",
    "living room": "لِیوینگ رُوم",
    "dining room": "دَیینینگ رُوم",
    "cow": "کَاو",
    "dog": "دُگ",
    "duck": "دَک",
    "frog": "فْراگ",
    "horse": "هُورس",
    "sheep": "شِیپ",
    "flying": "فْلایینگ",
    "jumping": "جَمپینگ",
    "running": "رَنینگ",
    "sleeping": "اِسْلیپینگ",
    "swimming": "سْویمینگ",
    "fruit": "فْرُوت",
    "hot dog": "هَت دُگ",
    "ice cream": "آیسْ کْریم",
    "juice": "جُوس",
    "milk": "مِلک",
    "pizza": "پیتْزَ",
    "ball": "بَال",
    "bike": "بَایک",
    "blocks": "بْلاکس",
    "cars": "کارْز",
    "doll": "دَال",
    "stuffed animals": "اِستافْت اَنیمالز",
    "couch": "کَاوْچ",
    "toy box": "تُوی بَاکس",
    "hitting": "هِیتینگ",
    "kicking": "کِیکینگ",
    "riding": "رَیدینگ",
    "singing": "سِنگینگ",
    "throwing": "ثْرُوینگ",
    "rock": "رَک",
    "student": "اِسْتیودِنت",
    "teacher": "تِیچِر",
    "door": "دُور",
    "window": "وِندو",
    "stand up": "اِسْتَند اَپ",
    "sit down": "سِت داوْن",
    "raise your hand": "رِیز یُور هَند",
    "clap your hands": "کْلَپ یُور هَندْز",
    "goodbye": "گُدبای",
}


def vocab(uid, word_en, meaning_fa, pron_fa, ex_en, ex_fa, category, source="CORE_CURRICULUM", image_key=None):
    wid = f"{uid}_v_{slug(word_en)}"
    return {
        "id": wid,
        "unitId": uid,
        "wordEn": word_en,
        "meaningFa": meaning_fa,
        "pronunciationHintFa": PRONUNCIATION_HINT_OVERRIDES.get(word_en.casefold(), pron_fa),
        "audioAsset": f"audio/{wid}.ogg",
        "exampleAudioAsset": f"audio/{uid}_ex_{slug(word_en)}.ogg",
        "imageKey": image_key or slug(word_en),
        "exampleEn": ex_en,
        "exampleFa": ex_fa,
        "category": category,
        "sourceTag": source,
    }


def grammar(uid, idx, title_en, title_fa, rule_en, rule_fa, pattern, examples, source="CORE_CURRICULUM"):
    return {
        "id": f"{uid}_g_{idx}",
        "unitId": uid,
        "titleEn": title_en,
        "titleFa": title_fa,
        "explanationEn": rule_en,
        "explanationFa": rule_fa,
        "pattern": pattern,
        "examples": [
            {
                "en": e[0],
                "fa": e[1],
                "audioAsset": f"audio/{uid}_gr_{idx}_e{i+1}.ogg",
            }
            for i, e in enumerate(examples)
        ],
        "sourceTag": source,
    }


def dialogue(uid, idx, title_en, title_fa, lines, source="CORE_CURRICULUM"):
    return {
        "id": f"{uid}_d_{idx}",
        "unitId": uid,
        "titleEn": title_en,
        "titleFa": title_fa,
        "lines": [
            {
                "speaker": ln[0],
                "textEn": ln[1],
                "textFa": ln[2],
                "audioAsset": f"audio/{uid}_d_{idx}_l{i+1}.ogg",
            }
            for i, ln in enumerate(lines)
        ],
        "sourceTag": source,
    }


SHUFFLED_OPTION_TYPES = {
    "MULTIPLE_CHOICE",
    "PICTURE_MATCHING",
    "LISTENING_QUIZ",
    "ODD_ONE_OUT",
    "FILL_IN_BLANKS",
    "PICTURE_DESCRIPTION",
    "DIALOGUE_COMPLETION",
    "INTERACTIVE_STORY",
    "QUICK_QUIZ",
}


def ex(
    uid,
    idx,
    ex_type,
    prompt_en,
    prompt_fa,
    options,
    correct,
    explanation_fa,
    hint_fa,
    difficulty="EASY",
    audio_asset=None,
    image_key=None,
    pairs=None,
    source="CORE_CURRICULUM",
    target_vocab_id=None,
    audio_text_en=None,
    answer_audio_asset=None,
    answer_audio_text_en=None,
):
    eid = f"{uid}_ex_{idx:02d}"
    final_options = list(options)
    if ex_type in SHUFFLED_OPTION_TYPES and len(final_options) > 1:
        final_options = deterministic_shuffle(final_options, eid)
    return {
        "id": eid,
        "unitId": uid,
        "type": ex_type,
        "promptEn": prompt_en,
        "promptFa": prompt_fa,
        "options": final_options,
        "correctAnswer": correct,
        "explanationFa": explanation_fa,
        "hintFa": hint_fa,
        "difficulty": difficulty,
        "audioAsset": audio_asset,
        "audioTextEn": audio_text_en,
        "answerAudioAsset": answer_audio_asset,
        "answerAudioTextEn": answer_audio_text_en,
        "imageKey": image_key,
        "pairs": pairs or [],
        "sourceTag": source,
        "targetVocabId": target_vocab_id,
    }


def build_standard_lessons(uid, unit_title_en, unit_title_fa, vocab_items, exercises, phonics_info, clil_info, value_info):
    v_ids = [v["id"] for v in vocab_items]
    half = max(1, len(v_ids) // 2)
    e_ids = [e["id"] for e in exercises]
    lessons = [
        {
            "id": f"{uid}_l1",
            "unitId": uid,
            "order": 1,
            "kind": "VOCABULARY",
            "titleEn": "New Words & Pictures",
            "titleFa": "واژگان جدید و تصویرها",
            "instructionFa": f"با کلمات اصلی درس «{unit_title_fa}» آشنا شو، تلفظ آمریکایی آن‌ها را بشنو و با تصویر یاد بگیر.",
            "objectives": [f"شناخت و تلفظ واژگان اصلی {unit_title_fa}"],
            "vocabularyIds": v_ids[:half],
            "exerciseIds": e_ids[:4],
            "sourceTag": "CORE_CURRICULUM",
        },
        {
            "id": f"{uid}_l2",
            "unitId": uid,
            "order": 2,
            "kind": "VOCABULARY_PLUS",
            "titleEn": "More Words & Listening",
            "titleFa": "واژگان بیشتر و تمرین شنیداری",
            "instructionFa": "بقیه واژگان این واحد را یاد بگیر و با گوش‌دادن، کلمه درست را تشخیص بده.",
            "objectives": ["تقویت مهارت شنیداری و یادآوری واژگان"],
            "vocabularyIds": v_ids[half:] if len(v_ids) > half else v_ids,
            "exerciseIds": e_ids[4:8],
            "sourceTag": "CORE_CURRICULUM",
        },
        {
            "id": f"{uid}_l3",
            "unitId": uid,
            "order": 3,
            "kind": "GRAMMAR",
            "titleEn": "Sentence Patterns",
            "titleFa": "الگوهای جمله و گرامر ساده",
            "instructionFa": "یاد بگیر چطور با کلمات جدید سؤال بپرسی و جمله‌های درست بسازی.",
            "objectives": ["ساخت جمله‌های کوتاه و کاربردی"],
            "vocabularyIds": v_ids[:6],
            "exerciseIds": e_ids[8:12],
            "sourceTag": "CORE_CURRICULUM",
        },
        {
            "id": f"{uid}_l4",
            "unitId": uid,
            "order": 4,
            "kind": "DIALOGUE",
            "titleEn": "Speak & Story Time",
            "titleFa": "مکالمه و داستان تعاملی",
            "instructionFa": "به مکالمه گوش بده، نقش یکی از شخصیت‌ها را تمرین کن و داستان را کامل کن.",
            "objectives": ["تمرین گفت‌وگو و خواندن داستان کوتاه"],
            "vocabularyIds": v_ids[:6],
            "exerciseIds": e_ids[12:15],
            "sourceTag": "CORE_CURRICULUM",
        },
        {
            "id": f"{uid}_l5",
            "unitId": uid,
            "order": 5,
            "kind": "PHONICS_CLIL",
            "titleEn": f"Phonics ({phonics_info['sounds']}) & World",
            "titleFa": f"فونیکس ({phonics_info['sounds']})، علم و فرهنگ",
            "instructionFa": f"صداهای {phonics_info['sounds']} را ترکیب کن، نکته علمی ({clil_info['titleFa']}) و ارزش اخلاقی ({value_info['titleFa']}) را یاد بگیر.",
            "objectives": [
                f"ترکیب صداهای {phonics_info['sounds']}",
                clil_info["titleFa"],
                value_info["titleFa"],
            ],
            "vocabularyIds": v_ids[-4:],
            "exerciseIds": e_ids[15:18],
            "sourceTag": "CORE_CURRICULUM",
        },
        {
            "id": f"{uid}_l6",
            "unitId": uid,
            "order": 6,
            "kind": "REVIEW_TEST",
            "titleEn": "Unit Review & Mini Challenge",
            "titleFa": "مرور کامل و چالش پایان واحد",
            "instructionFa": "تمام مهارت‌های شنیداری، خواندن، نوشتن و جمله‌سازی این واحد را با هم محک بزن!",
            "objectives": ["ارزیابی نهایی و تثبیت یادگیری واحد"],
            "vocabularyIds": v_ids,
            "exerciseIds": e_ids[18:],
            "sourceTag": "EXTRA_PRACTICE",
        },
    ]
    return lessons


def generate_rich_exercises(uid, vocab_list, gram_list, dlg_list, phonics, clil, extra_sentences):
    """Creates 20 diverse exercises covering all 19 required exercise types per unit."""
    v = vocab_list
    exercises = []

    def v_at(i):
        return v[i % len(v)]

    def distractors(target, count=3):
        pool = [item["wordEn"] for item in v if item["wordEn"] != target]
        res = [target] + pool[:count]
        return res

    def fa_distractors(target_fa, count=3):
        pool = [item["meaningFa"] for item in v if item["meaningFa"] != target_fa]
        return [target_fa] + pool[:count]

    # 1. MULTIPLE_CHOICE (vocab meaning — speaks ONLY the English prompt word, never the Persian answer)
    t0 = v_at(0)
    exercises.append(ex(
        uid, 1, "MULTIPLE_CHOICE",
        f"What does \"{t0['wordEn']}\" mean in Persian?",
        f"معنی فارسی واژه «{t0['wordEn']}» چیست؟",
        fa_distractors(t0["meaningFa"]),
        t0["meaningFa"],
        f"«{t0['wordEn']}» یعنی «{t0['meaningFa']}». مثال: {t0['exampleEn']}",
        f"به تصویر دقت کن! تلفظ تقریبی: {t0['pronunciationHintFa']}",
        "EASY", t0["audioAsset"], t0["imageKey"], source="CORE_CURRICULUM", target_vocab_id=t0["id"],
        audio_text_en=t0["wordEn"],
        answer_audio_asset=t0["exampleAudioAsset"],
        answer_audio_text_en=t0["exampleEn"],
    ))

    # 2. PICTURE_MATCHING (ZERO pre-answer audio spoiler! Answer audio plays after submitting)
    t1 = v_at(1)
    exercises.append(ex(
        uid, 2, "PICTURE_MATCHING",
        "Look at the picture and pick the matching English word.",
        "به تصویر نگاه کن و کلمه انگلیسی درست آن را انتخاب کن.",
        distractors(t1["wordEn"]),
        t1["wordEn"],
        f"آفرین! این تصویر «{t1['wordEn']}» ({t1['meaningFa']}) است.",
        f"این کلمه به معنی «{t1['meaningFa']}» است.",
        "EASY", None, t1["imageKey"], source="CORE_CURRICULUM", target_vocab_id=t1["id"],
        answer_audio_asset=t1["audioAsset"],
        answer_audio_text_en=t1["wordEn"],
    ))

    # 3. WORD_MATCHING (4 pairs)
    pair_items = [v_at(i) for i in range(4)]
    exercises.append(ex(
        uid, 3, "WORD_MATCHING",
        "Match each English word with its Persian meaning.",
        "هر کلمه انگلیسی را به معنی فارسی آن وصل کن.",
        [p["wordEn"] for p in pair_items],
        "|".join(f"{p['wordEn']}={p['meaningFa']}" for p in pair_items),
        "عالی! تمام جفت‌های انگلیسی و فارسی را درست تطبیق دادی.",
        "روی کلمه انگلیسی بزن و سپس معنی فارسی درست آن را انتخاب کن.",
        "EASY", None, None,
        pairs=[{"left": p["wordEn"], "right": p["meaningFa"], "imageKey": p["imageKey"]} for p in pair_items],
        source="CORE_CURRICULUM",
    ))

    # 4. LISTENING_QUIZ (Pure listening stimulus — speaks the target word; NO image spoiler!)
    t2 = v_at(2)
    exercises.append(ex(
        uid, 4, "LISTENING_QUIZ",
        "Listen carefully and choose the word you hear.",
        "با دقت گوش بده و کلمه‌ای که می‌شنوی انتخاب کن.",
        distractors(t2["wordEn"]),
        t2["wordEn"],
        f"در فایل صوتی کلمه «{t2['wordEn']}» به معنی «{t2['meaningFa']}» گفته شد.",
        f"می‌توانی دکمه پخش آرام را بزنی تا دوباره آهسته‌تر بشنوی. معنی: «{t2['meaningFa']}».",
        "EASY", t2["audioAsset"], None, source="CORE_CURRICULUM", target_vocab_id=t2["id"],
        audio_text_en=t2["wordEn"],
        answer_audio_asset=t2["exampleAudioAsset"],
        answer_audio_text_en=t2["exampleEn"],
    ))

    # 5. TRUE_OR_FALSE (Alternates True/False per unit; audio speaks ONLY the prompt word, never True/False!)
    t3 = v_at(3)
    t3_other = v_at(4)
    make_true = (sum(ord(ch) for ch in uid) % 2 == 0)
    shown_fa = t3["meaningFa"] if make_true else t3_other["meaningFa"]
    tf_answer = "True" if make_true else "False"
    exercises.append(ex(
        uid, 5, "TRUE_OR_FALSE",
        f"True or False: \"{t3['wordEn']}\" means \"{shown_fa}\".",
        f"درست یا غلط: آیا «{t3['wordEn']}» به معنی «{shown_fa}» است؟",
        ["True", "False"],
        tf_answer,
        f"«{t3['wordEn']}» به معنی «{t3['meaningFa']}» است.",
        f"به تصویر و تلفظ «{t3['wordEn']}» دقت کن.",
        "EASY", t3["audioAsset"], t3["imageKey"], source="CORE_CURRICULUM", target_vocab_id=t3["id"],
        audio_text_en=t3["wordEn"],
        answer_audio_asset=t3["exampleAudioAsset"],
        answer_audio_text_en=t3["exampleEn"],
    ))

    # 6. WORD_ORDERING (letter scramble — NO pre-answer audio spoiler; scrambled non-identity!)
    short_candidates = [w for w in v if w["wordEn"].isalpha() and 3 <= len(w["wordEn"]) <= 7]
    tw = short_candidates[0] if short_candidates else t0
    letters = list(tw["wordEn"].lower())
    exercises.append(ex(
        uid, 6, "WORD_ORDERING",
        f"Put the letters in order to spell: \"{tw['meaningFa']}\"",
        f"حروف را به ترتیب درست بچین تا کلمه «{tw['meaningFa']}» ساخته شود.",
        scramble_tiles(letters, f"{uid}_ex_06"),
        tw["wordEn"].lower(),
        f"املای درست: {tw['wordEn']} ({tw['meaningFa']}).",
        f"حرف اول این کلمه «{tw['wordEn'][0].upper()}» است.",
        "MEDIUM", None, tw["imageKey"], source="CORE_CURRICULUM", target_vocab_id=tw["id"],
        answer_audio_asset=tw["audioAsset"],
        answer_audio_text_en=tw["wordEn"],
    ))

    # 7. SPELLING_PRACTICE (Scrambled individual letters — NEVER a single full-word tile, NO spoiler!)
    ts = short_candidates[1] if len(short_candidates) > 1 else tw
    ts_letters = list(ts["wordEn"].lower())
    exercises.append(ex(
        uid, 7, "SPELLING_PRACTICE",
        f"Spell the English word for \"{ts['meaningFa']}\".",
        f"املای انگلیسی کلمه «{ts['meaningFa']}» را با مرتب‌کردن حروف بساز.",
        scramble_tiles(ts_letters, f"{uid}_ex_07"),
        ts["wordEn"].lower(),
        f"آفرین! املای دقیق آن «{ts['wordEn']}» است.",
        f"این کلمه {len(ts['wordEn'])} حرف دارد و با «{ts['wordEn'][0].upper()}» شروع می‌شود.",
        "MEDIUM", None, ts["imageKey"], source="CORE_CURRICULUM", target_vocab_id=ts["id"],
        answer_audio_asset=ts["audioAsset"],
        answer_audio_text_en=ts["wordEn"],
    ))

    # 8. ODD_ONE_OUT
    t4, t5, t6 = v_at(4), v_at(5), v_at(6)
    odd_word = "elephant" if uid != "unit_06" else "notebook"
    odd_fa = "فیل" if uid != "unit_06" else "دفترچه"
    exercises.append(ex(
        uid, 8, "ODD_ONE_OUT",
        "Which word does NOT belong to this unit's topic?",
        "کدام کلمه با موضوع این درس هم‌خانواده نیست؟",
        [t4["wordEn"], t5["wordEn"], t6["wordEn"], odd_word],
        odd_word,
        f"کلمه «{odd_word}» ({odd_fa}) به این گروه تعلق ندارد.",
        "سه کلمه دیگر از واژگان همین درس هستند!",
        "MEDIUM", None, None, source="EXTRA_PRACTICE",
    ))

    # 9. FILL_IN_BLANKS (from grammar example — full sentence audio plays AFTER answering!)
    g0 = gram_list[0]
    g_ex_obj = g0["examples"][0]
    g_ex_en = g_ex_obj["en"]
    g_ex_fa = g_ex_obj["fa"]
    words_in_sent = g_ex_en.replace("?", "").replace(".", "").replace("!", "").split()
    blank_word = words_in_sent[-1] if len(words_in_sent) >= 2 else t0["wordEn"]
    blanked = g_ex_en.replace(blank_word, "_____", 1)
    blank_opts = [blank_word] + [w["wordEn"] for w in v if w["wordEn"].lower() != blank_word.lower()][:3]
    exercises.append(ex(
        uid, 9, "FILL_IN_BLANKS",
        f"Fill in the blank: {blanked}",
        f"جای خالی را کامل کن: ({g_ex_fa})",
        blank_opts,
        blank_word,
        f"جمله کامل: «{g_ex_en}» یعنی «{g_ex_fa}».",
        f"به ترجمه فارسی دقت کن: {g_ex_fa}",
        "MEDIUM", None, v_at(0)["imageKey"], source="CORE_CURRICULUM",
        answer_audio_asset=g_ex_obj["audioAsset"],
        answer_audio_text_en=g_ex_en,
    ))

    # 10. SENTENCE_BUILDER (from extra_sentences[0] — guaranteed scrambled; full sentence audio after answer!)
    s0_en, s0_fa = extra_sentences[0]
    s0_tokens = s0_en.split()
    exercises.append(ex(
        uid, 10, "SENTENCE_BUILDER",
        "Tap the words in the right order to build the sentence.",
        f"کلمه‌ها را به ترتیب درست بچین تا این جمله ساخته شود: «{s0_fa}»",
        scramble_tiles(s0_tokens, f"{uid}_ex_10"),
        s0_en,
        f"جمله صحیح: {s0_en} ({s0_fa}).",
        f"جمله با کلمه «{s0_tokens[0]}» شروع می‌شود.",
        "MEDIUM", None, None, source="CORE_CURRICULUM",
        answer_audio_asset=f"audio/{uid}_ex_10_ans.ogg",
        answer_audio_text_en=s0_en,
    ))

    # 11. SENTENCE_BUILDER #2 (grammar question)
    s1_en, s1_fa = extra_sentences[1]
    s1_tokens = s1_en.split()
    exercises.append(ex(
        uid, 11, "SENTENCE_BUILDER",
        "Build the English sentence from the tiles.",
        f"جمله انگلیسی را بساز: «{s1_fa}»",
        scramble_tiles(s1_tokens, f"{uid}_ex_11"),
        s1_en,
        f"آفرین! جمله کامل: {s1_en}",
        f"اولین کلمه «{s1_tokens[0]}» است.",
        "MEDIUM", None, None, source="EXTRA_PRACTICE",
        answer_audio_asset=f"audio/{uid}_ex_11_ans.ogg",
        answer_audio_text_en=s1_en,
    ))

    # 12. PICTURE_DESCRIPTION (NO pre-answer spoiler! Full example sentence audio plays AFTER answer!)
    t7 = v_at(7)
    desc_correct = t7["exampleEn"]
    desc_opts = [
        desc_correct,
        v_at(0)["exampleEn"] if v_at(0)["exampleEn"] != desc_correct else "I see a purple bus.",
        v_at(2)["exampleEn"] if v_at(2)["exampleEn"] != desc_correct else "This is a blue star.",
    ]
    exercises.append(ex(
        uid, 12, "PICTURE_DESCRIPTION",
        "Choose the sentence that best describes the picture.",
        "جمله‌ای را انتخاب کن که تصویر را بهتر توصیف می‌کند.",
        desc_opts,
        desc_correct,
        f"درست است! «{desc_correct}» یعنی «{t7['exampleFa']}».",
        f"در تصویر «{t7['meaningFa']}» را می‌بینی.",
        "MEDIUM", None, t7["imageKey"], source="CORE_CURRICULUM", target_vocab_id=t7["id"],
        answer_audio_asset=t7["exampleAudioAsset"],
        answer_audio_text_en=desc_correct,
    ))

    # 13. DIALOGUE_COMPLETION (Plays ONLY the opening question line — NEVER the reply!)
    d0 = dlg_list[0]
    line_q = d0["lines"][0]
    line_a = d0["lines"][1]
    other_a = d0["lines"][-1]["textEn"] if len(d0["lines"]) > 2 and d0["lines"][-1]["textEn"] != line_a["textEn"] else "Goodbye!"
    exercises.append(ex(
        uid, 13, "DIALOGUE_COMPLETION",
        f"{line_q['speaker']}: \"{line_q['textEn']}\"\nHow should {line_a['speaker']} reply?",
        f"مکالمه را کامل کن! {line_q['speaker']} گفت: «{line_q['textFa']}». پاسخ درست چیست؟",
        [line_a["textEn"], other_a, "I don't know."],
        line_a["textEn"],
        f"پاسخ درست: «{line_a['textEn']}» ({line_a['textFa']}).",
        f"پاسخ باید به این معنی باشد: {line_a['textFa']}",
        "MEDIUM", line_q["audioAsset"], None, source="CORE_CURRICULUM",
        audio_text_en=line_q["textEn"],
        answer_audio_asset=line_a["audioAsset"],
        answer_audio_text_en=line_a["textEn"],
    ))

    # 14. INTERACTIVE_STORY (Plays ONLY the story lead-in sentence, NEVER the missing answer word!)
    story_s_en, story_s_fa = extra_sentences[2]
    t8 = v_at(8)
    exercises.append(ex(
        uid, 14, "INTERACTIVE_STORY",
        f"Pipo's Mini Story: {story_s_en} What does Pipo point to? ({t8['meaningFa']})",
        f"داستان کوچک پیپو: {story_s_fa} پیپو به «{t8['meaningFa']}» اشاره می‌کند. کلمه درست کدام است؟",
        distractors(t8["wordEn"]),
        t8["wordEn"],
        f"پیپو خیلی خوشحال شد! «{t8['wordEn']}» داستان را کامل کرد.",
        f"به معنی فارسی «{t8['meaningFa']}» دقت کن.",
        "MEDIUM", f"audio/{uid}_ex_14_prompt.ogg", t8["imageKey"], source="EXTRA_PRACTICE", target_vocab_id=t8["id"],
        audio_text_en=story_s_en,
        answer_audio_asset=t8["audioAsset"],
        answer_audio_text_en=t8["wordEn"],
    ))

    # 15. MEMORY_CARDS (mini inline 3-pair)
    mem_items = [v_at(i) for i in range(3, 6)]
    exercises.append(ex(
        uid, 15, "MEMORY_CARDS",
        "Flip and match all 3 word-meaning pairs!",
        "کارت‌ها را برگردان و هر ۳ جفت کلمه و معنی را پیدا کن!",
        [m["wordEn"] for m in mem_items],
        "|".join(f"{m['wordEn']}={m['meaningFa']}" for m in mem_items),
        "حافظه فوق‌العاده‌ای داری! همه جفت‌ها پیدا شدند.",
        "جای کارت‌هایی را که می‌بینی به خاطر بسپار.",
        "EASY", None, None,
        pairs=[{"left": m["wordEn"], "right": m["meaningFa"], "imageKey": m["imageKey"]} for m in mem_items],
        source="EXTRA_PRACTICE",
    ))

    # 16. WORD_PUZZLE (Phonics blending!)
    pw = phonics["blendWords"][0]
    p_letters = list(pw["word"])
    exercises.append(ex(
        uid, 16, "WORD_PUZZLE",
        f"Phonics Puzzle ({phonics['sounds']}): Blend the sounds to make \"{pw['fa']}\".",
        f"پازل فونیکس ({phonics['sounds']}): صداها را کنار هم بگذار تا کلمه «{pw['fa']}» ساخته شود.",
        scramble_tiles(p_letters, f"{uid}_ex_16"),
        pw["word"],
        f"آفرین! ترکیب صداهای «{pw['parts']}» می‌شود «{pw['word']}» ({pw['fa']}).",
        f"صداهای جداشده: {pw['parts']}",
        "MEDIUM", None, None, source="CORE_CURRICULUM",
        answer_audio_asset=f"audio/{uid}_ex_16_ans.ogg",
        answer_audio_text_en=pw["word"],
    ))

    # 17. DRAG_AND_DROP (CLIL / category grouping)
    clil_items = clil["keyWords"][:4]
    exercises.append(ex(
        uid, 17, "DRAG_AND_DROP",
        f"Place each {clil['titleEn']} word into its matching slot.",
        f"هر کلمه از بخش «{clil['titleFa']}» را در جای درست خودش قرار بده.",
        [c["en"] for c in clil_items],
        "|".join(f"{c['en']}={c['fa']}" for c in clil_items),
        f"عالی! مفاهیم {clil['titleFa']} را خیلی خوب یاد گرفتی.",
        "روی کلمه بزن و سپس روی معنی فارسی آن ضربه بزن تا جابه‌جا شود.",
        "MEDIUM", None, None,
        pairs=[{"left": c["en"], "right": c["fa"], "imageKey": slug(c["en"])} for c in clil_items],
        source="CORE_CURRICULUM",
    ))

    # 18. DICTATION (EMPTY options so real English keyboard input renders! Audio plays target word cleanly)
    td = short_candidates[2] if len(short_candidates) > 2 else ts
    exercises.append(ex(
        uid, 18, "DICTATION",
        "Listen to the word and type what you hear.",
        "به تلفظ کلمه گوش بده و آن را به انگلیسی بنویس.",
        [],
        td["wordEn"].lower(),
        f"دیکته عالی! کلمه درست «{td['wordEn']}» ({td['meaningFa']}) بود.",
        f"معنی این کلمه «{td['meaningFa']}» است و {len(td['wordEn'])} حرف دارد.",
        "HARD", td["audioAsset"], None, source="EXTRA_PRACTICE", target_vocab_id=td["id"],
        audio_text_en=td["wordEn"],
        answer_audio_asset=td["exampleAudioAsset"],
        answer_audio_text_en=td["exampleEn"],
    ))

    # 19. QUICK_QUIZ (ZERO pre-answer audio spoiler!)
    t9 = v_at(9)
    exercises.append(ex(
        uid, 19, "QUICK_QUIZ",
        f"Quick Quiz: Which English word means \"{t9['meaningFa']}\"?",
        f"آزمون سریع: کدام کلمه انگلیسی به معنی «{t9['meaningFa']}» است؟",
        distractors(t9["wordEn"]),
        t9["wordEn"],
        f"آفرین! «{t9['wordEn']}» یعنی «{t9['meaningFa']}».",
        f"تلفظ تقریبی: {t9['pronunciationHintFa']}",
        "EASY", None, t9["imageKey"], source="EXTRA_PRACTICE", target_vocab_id=t9["id"],
        answer_audio_asset=t9["audioAsset"],
        answer_audio_text_en=t9["wordEn"],
    ))

    # 20. CHALLENGE_MODE (Sentence Builder challenge — guaranteed scrambled word tiles!)
    s3_en, s3_fa = extra_sentences[3]
    s3_tokens = s3_en.split()
    exercises.append(ex(
        uid, 20, "CHALLENGE_MODE",
        "Unit Challenge! Put every word in the right place.",
        f"چالش نهایی واحد! این جمله را کامل و بدون اشتباه بساز: «{s3_fa}»",
        scramble_tiles(s3_tokens, f"{uid}_ex_20"),
        s3_en,
        f"فوق‌العاده! جمله «{s3_en}» را مثل یک قهرمان ساختی!",
        f"کلمه اول: {s3_tokens[0]} — کلمه آخر: {s3_tokens[-1]}",
        "HARD", None, None, source="EXTRA_PRACTICE",
        answer_audio_asset=f"audio/{uid}_ex_20_ans.ogg",
        answer_audio_text_en=s3_en,
    ))

    return exercises


def build_units():
    units = []

    # ------------------------------------------------------------------
    # PRE-UNIT: Welcome to Class!
    # ------------------------------------------------------------------
    w_vocab = [
        vocab("welcome", "student", "دانش‌آموز", "استیودنت", "I am a student.", "من یک دانش‌آموز هستم.", "classroom"),
        vocab("welcome", "teacher", "معلم", "تیچر", "Hello, teacher!", "سلام معلم!", "classroom"),
        vocab("welcome", "door", "دَر", "دور", "Point to the door.", "به در اشاره کن.", "classroom"),
        vocab("welcome", "window", "پنجره", "ویندو", "Look at the window.", "به پنجره نگاه کن.", "classroom"),
        vocab("welcome", "stand up", "بلند شو", "استند آپ", "Please stand up.", "لطفاً بلند شو.", "action"),
        vocab("welcome", "sit down", "بنشین", "سیت داون", "Please sit down.", "لطفاً بنشین.", "action"),
        vocab("welcome", "raise your hand", "دستت را بالا ببر", "رِیز یور هند", "Raise your hand in class.", "در کلاس دستت را بالا ببر.", "action"),
        vocab("welcome", "clap your hands", "دست بزن", "کلپ یور هندز", "Clap your hands twice!", "دو بار دست بزن!", "action"),
        vocab("welcome", "turn around", "بچرخ", "تِرن اَراوند", "Stand up and turn around.", "بلند شو و بچرخ.", "action"),
        vocab("welcome", "hello", "سلام", "هِلو", "Hello! What is your name?", "سلام! اسمت چیست؟", "greeting"),
        vocab("welcome", "goodbye", "خداحافظ", "گودبای", "Goodbye, my friend!", "خداحافظ دوست من!", "greeting"),
        vocab("welcome", "friend", "دوست", "فِرِند", "You are my friend.", "تو دوست من هستی.", "greeting", source="EXTRA_PRACTICE"),
    ]
    w_gram = [
        grammar("welcome", 1, "Greetings & Names", "سلام و معرفی خود",
                "Use 'Hello! What's your name?' to ask someone's name, and answer 'I'm ...'.",
                "برای پرسیدن اسم کسی می‌گوییم What's your name? و در جواب با I'm اسم خودمان را می‌گوییم.",
                "What's your name? -> I'm [Name].",
                [("Hello! What's your name?", "سلام! اسم تو چیست؟"),
                 ("I'm Sara.", "من سارا هستم."),
                 ("How are you? I'm fine, thanks.", "حالت چطور است؟ خوبم، ممنون.")]),
        grammar("welcome", 2, "Classroom Commands", "دستورهای ساده کلاس",
                "Teachers use short action phrases to guide the class.",
                "معلم با عبارت‌های کوتاه از ما می‌خواهد کاری انجام دهیم.",
                "Stand up! / Sit down! / Raise your hand!",
                [("Stand up, please.", "لطفاً بلند شو."),
                 ("Point to the door.", "به در اشاره کن.")]),
    ]
    w_dlg = [
        dialogue("welcome", 1, "First Day in Class", "اولین روز کلاس", [
            ("Teacher", "Hello! What's your name?", "سلام! اسم تو چیست؟"),
            ("Pipo", "Hi! I'm Pipo. How are you?", "سلام! من پیپو هستم. حالتان چطور است؟"),
            ("Teacher", "I'm fine, thanks. Welcome to class!", "خوبم ممنون. به کلاس خوش آمدی!"),
            ("Pipo", "Thank you! Goodbye!", "ممنونم! خداحافظ!"),
        ])
    ]
    w_phonics = {
        "sounds": "A–Z Basics",
        "titleFa": "آشنایی با صداهای پایه الفبا",
        "explanationFa": "اول نام حروف A تا Z را به ترتیب گوش کن؛ بعد صدای آغازین واژه‌های نمونه را جداگانه تمرین کن.",
        "audioTextEn": "The English alphabet: A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T, U, V, W, X, Y, Z.",

        "blendWords": [
            {"parts": "h-i", "word": "hi", "fa": "سلام"},
            {"parts": "m-e", "word": "me", "fa": "من"},
            {"parts": "g-o", "word": "go", "fa": "برو"},
        ],
    }
    w_clil = {
        "area": "Classroom Readiness",
        "titleEn": "Classroom Rules",
        "titleFa": "قوانین مهربانانه کلاس",
        "summaryFa": "در کلاس به معلم گوش می‌دهیم، دستمان را بالا می‌بریم و با دوستانمان مهربان هستیم.",
        "keyWords": [
            {"en": "listen", "fa": "گوش دادن"},
            {"en": "look", "fa": "نگاه کردن"},
            {"en": "say", "fa": "گفتن"},
            {"en": "point", "fa": "اشاره کردن"},
        ],
    }
    w_value = {
        "titleEn": "Be Ready & Friendly",
        "titleFa": "آماده و دوست‌داشتنی باش",
        "descriptionFa": "وقتی وارد کلاس می‌شویم با لبخند سلام می‌کنیم و به دستورهای معلم توجه می‌کنیم.",
        "practicePhraseEn": "Hello, teacher! I am ready.",
        "practicePhraseFa": "سلام معلم! من آماده‌ام.",
    }
    w_ex = generate_rich_exercises("welcome", w_vocab, w_gram, w_dlg, w_phonics, w_clil, [
        ("Hello! I am Pipo.", "سلام! من پیپو هستم."),
        ("How are you?", "حالت چطور است؟"),
        ("Pipo walks into the sunny classroom.", "پیپو وارد کلاس آفتابی می‌شود."),
        ("Please sit down and listen.", "لطفاً بنشین و گوش بده."),
    ])
    units.append({
        "id": "welcome",
        "order": 0,
        "unitNumber": 0,
        "code": "PRE",
        "titleEn": "Welcome to Class!",
        "titleFa": "خوش آمدی به کلاس!",
        "subtitleFa": "آماده‌سازی، سلام و احوالپرسی و دستورات ساده کلاسی",
        "themeColorHex": "#0EA5E9",
        "accentColorHex": "#38BDF8",
        "bookPagesRef": "pp. a–d",
        "objectives": [
            {"en": "Greet teachers and classmates politely", "fa": "سلام و احوالپرسی مؤدبانه با معلم و همکلاسی‌ها"},
            {"en": "Introduce yourself with your name", "fa": "معرفی خود به زبان انگلیسی"},
            {"en": "Follow simple classroom instructions", "fa": "درک و انجام دستورهای ساده کلاسی"},
        ],
        "vocabulary": w_vocab,
        "grammarPatterns": w_gram,
        "dialogues": w_dlg,
        "phonics": w_phonics,
        "clil": w_clil,
        "culture": {
            "titleEn": "Saying Hello Around the World",
            "titleFa": "سلام کردن در کشورهای مختلف",
            "summaryFa": "بچه‌ها در همه دنیا وقتی وارد مدرسه می‌شوند به زبان خودشان با لبخند سلام می‌کنند.",
        },
        "values": w_value,
        "story": {
            "titleEn": "Pipo's First School Day",
            "titleFa": "اولین روز مدرسه پیپو",
            "panels": [
                {"en": "Pipo arrives at the classroom door and smiles.", "fa": "پیپو به در کلاس می‌رسد و لبخند می‌زند."},
                {"en": "The teacher says, 'Hello! What's your name?'", "fa": "معلم می‌گوید: «سلام! اسمت چیست؟»"},
                {"en": "'I'm Pipo!' says Pipo happily and sits down.", "fa": "پیپو با خوشحالی می‌گوید: «من پیپو هستم!» و می‌نشیند."},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("welcome", "Welcome to Class!", "خوش آمدی به کلاس!", w_vocab, w_ex, w_phonics, w_clil, w_value),
        "exercises": w_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 1: Good Morning, Class!
    # ------------------------------------------------------------------
    u1_vocab = [
        vocab("unit_01", "backpack", "کوله‌پشتی", "بَک‌پَک", "My backpack is blue.", "کوله‌پشتی من آبی است.", "classroom_items"),
        vocab("unit_01", "book", "کتاب", "بوک", "It is a green book.", "این یک کتاب سبز است.", "classroom_items"),
        vocab("unit_01", "chair", "صندلی", "چِر", "It is a yellow chair.", "این یک صندلی زرد است.", "classroom_items"),
        vocab("unit_01", "crayon", "مداد شمعی", "کرِیان", "They are red crayons.", "آن‌ها مداد شمعی‌های قرمز هستند.", "classroom_items"),
        vocab("unit_01", "desk", "میز تحریر", "دِسک", "My book is on the desk.", "کتاب من روی میز است.", "classroom_items"),
        vocab("unit_01", "eraser", "پاک‌کن", "ایرِیسر", "It is a white eraser.", "این یک پاک‌کن سفید است.", "classroom_items"),
        vocab("unit_01", "marker", "ماژیک", "مارکر", "It is a blue marker.", "این یک ماژیک آبی است.", "classroom_items"),
        vocab("unit_01", "pen", "خودکار", "پِن", "It is a red pen.", "این یک خودکار قرمز است.", "classroom_items"),
        vocab("unit_01", "pencil", "مداد", "پِنسل", "I have two yellow pencils.", "من دو مداد زرد دارم.", "classroom_items"),
        vocab("unit_01", "ruler", "خط‌کش", "رولِر", "What is it? It is a ruler.", "این چیست؟ این یک خط‌کش است.", "classroom_items"),
        vocab("unit_01", "red", "قرمز", "رِد", "The crayon is red.", "مداد شمعی قرمز است.", "colors"),
        vocab("unit_01", "blue", "آبی", "بلو", "The pen is blue.", "خودکار آبی است.", "colors"),
        vocab("unit_01", "green", "سبز", "گرین", "The eraser is green.", "پاک‌کن سبز است.", "colors"),
        vocab("unit_01", "yellow", "زرد", "یِلو", "The pencil is yellow.", "مداد زرد است.", "colors"),
    ]
    u1_gram = [
        grammar("unit_01", 1, "What is it? / It's a...", "پرسیدن درباره یک وسیله",
                "Use 'What is it?' for ONE object. Answer with 'It's a...' (or 'It's an eraser').",
                "وقتی درباره یک وسیله سؤال می‌پرسیم می‌گوییم What is it? و در جواب می‌گوییم It's a ... (قبل از کلمه‌هایی مثل eraser که با صدای مصوت شروع می‌شوند an می‌آید).",
                "What is it? -> It's a ruler. / It's an eraser.",
                [("What is it? It's a ruler.", "این چیست؟ یک خط‌کش است."),
                 ("What is it? It's an eraser.", "این چیست؟ یک پاک‌کن است.")]),
        grammar("unit_01", 2, "What are they? / They're...", "پرسیدن درباره چند وسیله",
                "Use 'What are they?' for TWO OR MORE objects. Answer with 'They're...' and add -s.",
                "وقتی چند وسیله داریم می‌پرسیم What are they? و در جواب می‌گوییم They're ... و آخر اسم s جمع می‌گذاریم.",
                "What are they? -> They're crayons.",
                [("What are they? They're crayons.", "آن‌ها چیستند؟ مداد شمعی هستند."),
                 ("They're green pens.", "آن‌ها خودکارهای سبز هستند.")]),
    ]
    u1_dlg = [
        dialogue("unit_01", 1, "In My Backpack", "داخل کوله‌پشتی من", [
            ("Mina", "Good morning! What is it?", "صبح بخیر! این چیست؟"),
            ("Ali", "It's a yellow pencil.", "یک مداد زرد است."),
            ("Mina", "And what are they?", "و آن‌ها چیستند؟"),
            ("Ali", "They're red and blue crayons!", "آن‌ها مداد شمعی‌های قرمز و آبی هستند!"),
        ])
    ]
    u1_phonics = {
        "sounds": "a, t, p, n",
        "audioTextEn": "Letter names A, T, P, and N. Example words: pat, tap, pan, ant, and nap.",
        "titleFa": "صداهای a, t, p, n",
        "explanationFa": "با ترکیب چهار صدای a (/æ/)، t (/t/)، p (/p/) و n (/n/) می‌توانی کلمه‌های کوتاه واقعی بخوانی!",
        "blendWords": [
            {"parts": "p-a-t", "word": "pat", "fa": "نوازش آرام"},
            {"parts": "t-a-p", "word": "tap", "fa": "ضربه زدن / شیر آب"},
            {"parts": "p-a-n", "word": "pan", "fa": "ماهیتابه"},
            {"parts": "a-n-t", "word": "ant", "fa": "مورچه"},
            {"parts": "n-a-p", "word": "nap", "fa": "چرت کوتاه"},
        ],
    }
    u1_clil = {
        "area": "Math",
        "titleEn": "Counting 1 to 10",
        "titleFa": "ریاضی: شمارش ۱ تا ۱۰",
        "summaryFa": "عددها را از ۱ تا ۱۰ ببین و به انگلیسی بشمار؛ روی هر کارت بزن تا تلفظش را بشنوی.",
        "keyWords": [
            {"en": "one", "fa": "یک (۱)"},
            {"en": "two", "fa": "دو (۲)"},
            {"en": "three", "fa": "سه (۳)"},
            {"en": "four", "fa": "چهار (۴)"},
            {"en": "five", "fa": "پنج (۵)"},
            {"en": "six", "fa": "شش (۶)"},
            {"en": "seven", "fa": "هفت (۷)"},
            {"en": "eight", "fa": "هشت (۸)"},
            {"en": "nine", "fa": "نه (۹)"},
            {"en": "ten", "fa": "ده (۱۰)"},
        ],
    }
    u1_value = {
        "titleEn": "Be Polite",
        "titleFa": "مؤدب باش",
        "descriptionFa": "در کلاس همیشه از کلمات زیبا مثل Please (لطفاً)، Thank you (ممنون) و You're welcome (خواهش می‌کنم) استفاده می‌کنیم.",
        "practicePhraseEn": "Thank you! — You're welcome!",
        "practicePhraseFa": "ممنونم! — خواهش می‌کنم!",
    }
    u1_ex = generate_rich_exercises("unit_01", u1_vocab, u1_gram, u1_dlg, u1_phonics, u1_clil, [
        ("It is a blue ruler.", "این یک خط‌کش آبی است."),
        ("What are they?", "آن‌ها چیستند؟"),
        ("Pipo opens his bright classroom backpack.", "پیپو کوله‌پشتی رنگی کلاسی‌اش را باز می‌کند."),
        ("They are green pencils.", "آن‌ها مدادهای سبز هستند."),
    ])
    units.append({
        "id": "unit_01",
        "order": 1,
        "unitNumber": 1,
        "code": "U1",
        "titleEn": "Good Morning, Class!",
        "titleFa": "صبح بخیر، کلاس!",
        "subtitleFa": "وسایل مدرسه، رنگ‌ها، شمارش ۱ تا ۱۰ و ادب کلاسی",
        "themeColorHex": "#2563EB",
        "accentColorHex": "#60A5FA",
        "bookPagesRef": "pp. 4–15",
        "objectives": [
            {"en": "Name classroom objects and basic colors", "fa": "نام‌بردن وسایل کلاس و رنگ‌های اصلی"},
            {"en": "Ask and answer with What is it? / What are they?", "fa": "پرسش و پاسخ درباره یک یا چند وسیله"},
            {"en": "Count classroom objects from 1 to 10", "fa": "شمارش وسایل کلاس از ۱ تا ۱۰"},
            {"en": "Blend phonics sounds a, t, p, n and use polite words", "fa": "خواندن صداهای a, t, p, n و استفاده از کلمات مؤدبانه"},
        ],
        "vocabulary": u1_vocab,
        "grammarPatterns": u1_gram,
        "dialogues": u1_dlg,
        "phonics": u1_phonics,
        "clil": u1_clil,
        "culture": {
            "titleEn": "Classrooms Around the World",
            "titleFa": "کلاس‌های درس در سراسر دنیا",
            "summaryFa": "کلاس‌های درس در ایران، کنیا، آمریکا و چین شکل‌های متفاوتی دارند، اما در همه آن‌ها دانش‌آموزان کتاب، مداد و میز دارند!",
        },
        "values": u1_value,
        "story": {
            "titleEn": "The Colorful Pencil Case",
            "titleFa": "جامدادی رنگارنگ",
            "panels": [
                {"en": "Pipo looks on the desk. 'What is it?'", "fa": "پیپو به میز نگاه می‌کند و می‌پرسد: «این چیست؟»"},
                {"en": "'It's a green ruler and three red crayons!'", "fa": "«این یک خط‌کش سبز و سه مداد شمعی قرمز است!»"},
                {"en": "Pipo says 'Thank you!' to his helpful friend.", "fa": "پیپو به دوست مهربانش می‌گوید: «ممنونم!»"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_01", "Good Morning, Class!", "صبح بخیر، کلاس!", u1_vocab, u1_ex, u1_phonics, u1_clil, u1_value),
        "exercises": u1_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 2: My Family
    # ------------------------------------------------------------------
    u2_vocab = [
        vocab("unit_02", "mother", "مادر", "مادِر", "This is my mother.", "این مادر من است.", "family"),
        vocab("unit_02", "father", "پدر", "فادِر", "This is my father.", "این پدر من است.", "family"),
        vocab("unit_02", "brother", "برادر", "برادِر", "I have one brother.", "من یک برادر دارم.", "family"),
        vocab("unit_02", "sister", "خواهر", "سیستِر", "I have two sisters.", "من دو خواهر دارم.", "family"),
        vocab("unit_02", "grandfather", "پدربزرگ", "گِرَندفادِر", "My grandfather is kind.", "پدربزرگ من مهربان است.", "family"),
        vocab("unit_02", "grandmother", "مادربزرگ", "گِرَندمادِر", "My grandmother smiles.", "مادربزرگ من لبخند می‌زند.", "family"),
        vocab("unit_02", "me", "من", "می", "Look at the photo! That is me.", "به عکس نگاه کن! آن من هستم.", "family"),
        vocab("unit_02", "photo album", "آلبوم عکس", "فوتو آلبوم", "We look at our photo album.", "ما به آلبوم عکسمان نگاه می‌کنیم.", "family"),
        vocab("unit_02", "boy", "پسر", "بوی", "This boy is my brother.", "این پسر برادر من است.", "people"),
        vocab("unit_02", "girl", "دختر", "گِرل", "This girl is my sister.", "این دختر خواهر من است.", "people"),
        vocab("unit_02", "man", "مرد", "مَن", "That man is my father.", "آن مرد پدر من است.", "people"),
        vocab("unit_02", "woman", "زن", "وومَن", "That woman is my mother.", "آن زن مادر من است.", "people"),
    ]
    u2_gram = [
        grammar("unit_02", 1, "How many... do you have?", "پرسیدن تعداد اعضای خانواده",
                "Ask 'How many brothers and sisters do you have?' Answer 'I have one brother / two sisters.'",
                "برای پرسیدن تعداد برادر و خواهر از How many ... do you have? استفاده می‌کنیم و با I have پاسخ می‌دهیم.",
                "How many brothers do you have? -> I have one brother.",
                [("How many sisters do you have?", "چند تا خواهر داری؟"),
                 ("I have two sisters.", "من دو خواهر دارم."),
                 ("I have one brother.", "من یک برادر دارم.")]),
        grammar("unit_02", 2, "He's / She's my...", "معرفی اعضای خانواده",
                "Use 'He's' for a boy or man, and 'She's' for a girl or woman.",
                "برای پسر یا مرد از He's و برای دختر یا زن از She's استفاده می‌کنیم.",
                "He's my father. / She's my mother.",
                [("Who is he? He's my grandfather.", "او کیست؟ او پدربزرگ من است."),
                 ("Who is she? She's my sister.", "او کیست؟ او خواهر من است.")]),
    ]
    u2_dlg = [
        dialogue("unit_02", 1, "Our Family Album", "آلبوم خانواده ما", [
            ("Nadia", "Who is she?", "او کیست؟"),
            ("Reza", "She's my grandmother.", "او مادربزرگ من است."),
            ("Nadia", "How many brothers and sisters do you have?", "چند تا برادر و خواهر داری؟"),
            ("Reza", "I have one brother and one sister!", "من یک برادر و یک خواهر دارم!"),
        ])
    ]
    u2_phonics = {
        "sounds": "i, s, b, d",
        "audioTextEn": "Letter names I, S, B, and D. Example words: sit, pin, dad, sad, and bat.",
        "titleFa": "صداهای i, s, b, d",
        "explanationFa": "با ترکیب صداهای کوتاه i (/ɪ/)، s (/s/)، b (/b/) و d (/d/) کلمه‌های جدید بخوان!",
        "blendWords": [
            {"parts": "s-i-t", "word": "sit", "fa": "نشستن"},
            {"parts": "p-i-n", "word": "pin", "fa": "سنجاق"},
            {"parts": "d-a-d", "word": "dad", "fa": "بابا"},
            {"parts": "s-a-d", "word": "sad", "fa": "ناراحت"},
            {"parts": "b-a-t", "word": "bat", "fa": "چوب بازی / خفاش"},
        ],
    }
    u2_clil = {
        "area": "Social Science",
        "titleEn": "People in Our Community",
        "titleFa": "علوم اجتماعی: شناخت افراد",
        "summaryFa": "می‌توانیم افراد را با کلمات boy (پسر)، girl (دختر)، man (مرد) و woman (زن) معرفی کنیم.",
        "keyWords": [
            {"en": "boy", "fa": "پسر"},
            {"en": "girl", "fa": "دختر"},
            {"en": "man", "fa": "مرد"},
            {"en": "woman", "fa": "زن"},
        ],
    }
    u2_value = {
        "titleEn": "Help Your Family",
        "titleFa": "به خانواده‌ات کمک کن",
        "descriptionFa": "کمک کردن به مادر، پدر، خواهر و برادر خانه را پر از شادی می‌کند.",
        "practicePhraseEn": "Can I help you? — Yes, thank you!",
        "practicePhraseFa": "می‌توانم کمکت کنم؟ — بله، ممنونم!",
    }
    u2_ex = generate_rich_exercises("unit_02", u2_vocab, u2_gram, u2_dlg, u2_phonics, u2_clil, [
        ("I have one brother.", "من یک برادر دارم."),
        ("She is my mother.", "او مادر من است."),
        ("Pipo opens a warm family photo album.", "پیپو یک آلبوم عکس خانوادگی دوست‌داشتنی باز می‌کند."),
        ("How many sisters do you have?", "چند تا خواهر داری؟"),
    ])
    units.append({
        "id": "unit_02",
        "order": 2,
        "unitNumber": 2,
        "code": "U2",
        "titleEn": "My Family",
        "titleFa": "خانواده من",
        "subtitleFa": "اعضای خانواده، معرفی افراد و کمک کردن در خانواده",
        "themeColorHex": "#7C3AED",
        "accentColorHex": "#A78BFA",
        "bookPagesRef": "pp. 16–27",
        "objectives": [
            {"en": "Name family members clearly", "fa": "نام‌بردن اعضای خانواده به انگلیسی"},
            {"en": "Ask and answer about brothers and sisters", "fa": "پرسش و پاسخ درباره تعداد برادر و خواهر"},
            {"en": "Identify boy, girl, man, woman", "fa": "تشخیص واژگان boy, girl, man, woman"},
            {"en": "Blend phonics sounds i, s, b, d", "fa": "خواندن و ترکیب صداهای i, s, b, d"},
        ],
        "vocabulary": u2_vocab,
        "grammarPatterns": u2_gram,
        "dialogues": u2_dlg,
        "phonics": u2_phonics,
        "clil": u2_clil,
        "culture": {
            "titleEn": "Popular Names Around the World",
            "titleFa": "اسم‌های پرطرفدار در جهان",
            "summaryFa": "در هر کشور اسم‌های قشنگ و پرطرفداری وجود دارد؛ مثل سارا و علی در ایران یا ماریا و لوئیس در اسپانیا!",
        },
        "values": u2_value,
        "story": {
            "titleEn": "A Big Family Picnic",
            "titleFa": "پیک‌نیک بزرگ خانوادگی",
            "panels": [
                {"en": "Grandfather and grandmother bring apples.", "fa": "پدربزرگ و مادربزرگ سیب می‌آورند."},
                {"en": "Pipo asks, 'Can I help you?'", "fa": "پیپو می‌پرسد: «می‌توانم کمکتان کنم؟»"},
                {"en": "Everyone smiles for the family photo!", "fa": "همه برای عکس خانوادگی لبخند می‌زنند!"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_02", "My Family", "خانواده من", u2_vocab, u2_ex, u2_phonics, u2_clil, u2_value),
        "exercises": u2_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 3: My Body
    # ------------------------------------------------------------------
    u3_vocab = [
        vocab("unit_03", "head", "سر", "هِد", "Touch your head.", "سرت را لمس کن.", "body"),
        vocab("unit_03", "hair", "مو", "هِیر", "She has long hair.", "او موی بلند دارد.", "body"),
        vocab("unit_03", "eye", "چشم", "آی", "I have two eyes.", "من دو چشم دارم.", "body"),
        vocab("unit_03", "ear", "گوش", "ایِر", "I hear with my ears.", "من با گوش‌هایم می‌شنوم.", "body"),
        vocab("unit_03", "nose", "بینی", "نُوز", "I smell with my nose.", "من با بینی‌ام بو می‌کشم.", "body"),
        vocab("unit_03", "mouth", "دهان", "ماوث", "I taste with my mouth.", "من با دهانم مزه می‌کنم.", "body"),
        vocab("unit_03", "arm", "بازو / دست", "آرم", "Raise your arm!", "بازویت را بالا ببر!", "body"),
        vocab("unit_03", "hand", "دست (کف دست)", "هَند", "Wash your hands.", "دست‌هایت را بشوی.", "body"),
        vocab("unit_03", "fingers", "انگشتان دست", "فینگِرز", "I have ten fingers.", "من ده انگشت دست دارم.", "body"),
        vocab("unit_03", "leg", "پا (ساق و ران)", "لِگ", "I have two legs.", "من دو پا دارم.", "body"),
        vocab("unit_03", "foot", "پا (مچ تا پنجه)", "فوت", "One foot, two feet!", "یک پا، دو پا!", "body"),
        vocab("unit_03", "toes", "انگشتان پا", "تُوز", "Wiggle your ten toes!", "ده انگشت پایت را تکان بده!", "body"),
        vocab("unit_03", "big", "بزرگ", "بیگ", "It has big ears.", "گوش‌های بزرگ دارد.", "size"),
        vocab("unit_03", "small", "کوچک", "اسمال", "She has a small nose.", "او بینی کوچکی دارد.", "size"),
        vocab("unit_03", "long", "بلند / دراز", "لانگ", "He has long legs.", "او پاهای بلندی دارد.", "size"),
        vocab("unit_03", "short", "کوتاه", "شورت", "He has short hair.", "او موی کوتاه دارد.", "size"),
    ]
    u3_gram = [
        grammar("unit_03", 1, "Does he/she have...?", "پرسیدن درباره ویژگی‌های ظاهری",
                "Use 'Does she/he have...?' Answer 'Yes, she/he does.' or 'No, she/he doesn't.'",
                "برای پرسیدن درباره ظاهر یک نفر از Does she/he have ...? استفاده می‌کنیم. در جواب کوتاه Yes, she does یا No, she doesn't می‌گوییم.",
                "Does she have long hair? -> Yes, she does. / No, she doesn't.",
                [("Does she have long hair?", "آیا او موی بلند دارد؟"),
                 ("Yes, she does.", "بله، دارد."),
                 ("No, he doesn't. He has short hair.", "نه، ندارد. او موی کوتاه دارد.")]),
        grammar("unit_03", 2, "I have / Do you have...?", "گفتن درباره اعضای بدن خودمان",
                "Use 'I have...' to talk about yourself and 'Do you have...?' to ask a friend.",
                "برای خودمان می‌گوییم I have ... و از دوستمان می‌پرسیم Do you have ...?",
                "Do you have big eyes? -> Yes, I do.",
                [("I have ten fingers.", "من ده انگشت دست دارم."),
                 ("Do you have small hands? Yes, I do.", "آیا دست‌های کوچکی داری؟ بله دارم.")]),
    ]
    u3_dlg = [
        dialogue("unit_03", 1, "Guess the Robot!", "ربات را حدس بزن!", [
            ("Tara", "Does your robot have big eyes?", "آیا ربات تو چشم‌های بزرگ دارد؟"),
            ("Kian", "Yes, it does! And it has short arms.", "بله دارد! و دست‌های کوتاهی دارد."),
            ("Tara", "Does it have a small nose?", "آیا بینی کوچکی دارد؟"),
            ("Kian", "No, it doesn't. It has a big red nose!", "نه ندارد. یک بینی قرمز بزرگ دارد!"),
        ])
    ]
    u3_phonics = {
        "sounds": "e, c, g, m",
        "audioTextEn": "Letter names E, C, G, and M. Example words: pet, cat, mat, cap, and map.",
        "titleFa": "صداهای e, c, g, m",
        "explanationFa": "صداهای e (/ɛ/)، c (/k/)، g (/ɡ/) و m (/m/) را کنار هم بگذار و بخوان!",
        "blendWords": [
            {"parts": "p-e-t", "word": "pet", "fa": "حیوان خانگی"},
            {"parts": "c-a-t", "word": "cat", "fa": "گربه"},
            {"parts": "m-a-t", "word": "mat", "fa": "زیرانداز"},
            {"parts": "c-a-p", "word": "cap", "fa": "کلاه لبه‌دار"},
            {"parts": "m-a-p", "word": "map", "fa": "نقشه"},
        ],
    }
    u3_clil = {
        "area": "Life Science",
        "titleEn": "Our Senses",
        "titleFa": "علوم زیستی: حواس ما",
        "summaryFa": "با چشم می‌بینیم (see)، با بینی بو می‌کشیم (smell)، با دهان می‌چشیم (taste) و با گوش می‌شنویم (hear).",
        "keyWords": [
            {"en": "see", "fa": "دیدن"},
            {"en": "smell", "fa": "بوییدن"},
            {"en": "taste", "fa": "چشیدن"},
            {"en": "hear", "fa": "شنیدن"},
        ],
    }
    u3_value = {
        "titleEn": "Keep Clean",
        "titleFa": "تمیز بمان",
        "descriptionFa": "قبل از غذا و بعد از بازی، دست‌هایمان را با صابون می‌شوییم، آبکشی می‌کنیم و خشک می‌کنیم.",
        "practicePhraseEn": "I wash my hands with soap.",
        "practicePhraseFa": "من دست‌هایم را با صابون می‌شویم.",
    }
    u3_ex = generate_rich_exercises("unit_03", u3_vocab, u3_gram, u3_dlg, u3_phonics, u3_clil, [
        ("She has long hair.", "او موی بلند دارد."),
        ("I have two eyes.", "من دو چشم دارم."),
        ("Pipo draws a friendly cartoon robot.", "پیپو یک ربات کارتونی مهربان می‌کشد."),
        ("Does he have big ears?", "آیا او گوش‌های بزرگ دارد؟"),
    ])
    units.append({
        "id": "unit_03",
        "order": 3,
        "unitNumber": 3,
        "code": "U3",
        "titleEn": "My Body",
        "titleFa": "بدن من",
        "subtitleFa": "اعضای بدن، صفت‌های اندازه، حواس و بهداشت",
        "themeColorHex": "#0D9488",
        "accentColorHex": "#2DD4BF",
        "bookPagesRef": "pp. 28–39",
        "objectives": [
            {"en": "Name parts of the body and size adjectives", "fa": "نام‌بردن اعضای بدن و صفت‌های اندازه"},
            {"en": "Ask and answer with Does he/she have...?", "fa": "پرسش و پاسخ درباره ویژگی‌های ظاهری"},
            {"en": "Connect body parts to senses (see, smell, taste, hear)", "fa": "شناخت حواس و اعضای مرتبط با آن‌ها"},
            {"en": "Blend phonics e, c, g, m and practice hygiene habits", "fa": "تمرین صداهای e, c, g, m و رعایت نظافت"},
        ],
        "vocabulary": u3_vocab,
        "grammarPatterns": u3_gram,
        "dialogues": u3_dlg,
        "phonics": u3_phonics,
        "clil": u3_clil,
        "culture": {
            "titleEn": "Flags Around the World",
            "titleFa": "پرچم‌های جهان",
            "summaryFa": "پرچم کشورها رنگ‌های گوناگونی دارند؛ مثل سبز و سفید و قرمز در پرچم ایران، یا پرچم برزیل و ایرلند!",
        },
        "values": u3_value,
        "story": {
            "titleEn": "Clean Hands, Happy Pipo!",
            "titleFa": "دست‌های تمیز، پیپوی شاد!",
            "panels": [
                {"en": "Pipo plays outside and his hands get dusty.", "fa": "پیپو بیرون بازی می‌کند و دست‌هایش خاکی می‌شود."},
                {"en": "Pipo washes with soap and rinses with water.", "fa": "پیپو با صابون می‌شوید و با آب آبکشی می‌کند."},
                {"en": "Now Pipo's clean hands are ready for lunch!", "fa": "حالا دست‌های تمیز پیپو آماده ناهار است!"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_03", "My Body", "بدن من", u3_vocab, u3_ex, u3_phonics, u3_clil, u3_value),
        "exercises": u3_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 4: My Favorite Clothes
    # ------------------------------------------------------------------
    u4_vocab = [
        vocab("unit_04", "hat", "کلاه", "هَت", "I am wearing a green hat.", "من یک کلاه سبز پوشیده‌ام.", "clothes"),
        vocab("unit_04", "shirt", "پیراهن", "شِرت", "He is wearing a blue shirt.", "او یک پیراهن آبی پوشیده است.", "clothes"),
        vocab("unit_04", "T-shirt", "تی‌شرت", "تی‌شِرت", "My T-shirt is yellow.", "تی‌شرت من زرد است.", "clothes"),
        vocab("unit_04", "blouse", "بلوز", "بلاوز", "She is wearing a white blouse.", "او یک بلوز سفید پوشیده است.", "clothes"),
        vocab("unit_04", "jacket", "ژاکت / کاپشن", "جَکِت", "Wear your jacket when it is cold.", "وقتی هوا سرد است کاپشنت را بپوش.", "clothes"),
        vocab("unit_04", "pants", "شلوار", "پَنتس", "She is wearing red pants.", "او شلوار قرمز پوشیده است.", "clothes"),
        vocab("unit_04", "shorts", "شلوارک", "شورتس", "I wear shorts on hot days.", "روزهای گرم شلوارک می‌پوشم.", "clothes"),
        vocab("unit_04", "skirt", "دامن", "اسکِرت", "Her skirt is green.", "دامن او سبز است.", "clothes"),
        vocab("unit_04", "dress", "پیراهن دخترانه", "دِرِس", "That is a new dress.", "آن یک پیراهن نو است.", "clothes"),
        vocab("unit_04", "shoes", "کفش", "شوز", "My shoes are new.", "کفش‌های من نو هستند.", "clothes"),
        vocab("unit_04", "boots", "چکمه", "بوتس", "I wear boots in wet weather.", "در هوای بارانی چکمه می‌پوشم.", "clothes"),
        vocab("unit_04", "gloves", "دستکش", "گلاوز", "Warm gloves keep my hands cozy.", "دستکش گرم دست‌هایم را گرم نگه می‌دارد.", "clothes"),
        vocab("unit_04", "new", "نو / جدید", "نیو", "I have a new jacket.", "من یک کاپشن نو دارم.", "adjectives"),
        vocab("unit_04", "old", "کهنه / قدیمی", "اُلد", "These are my old shoes.", "این‌ها کفش‌های قدیمی من هستند.", "adjectives"),
    ]
    u4_gram = [
        grammar("unit_04", 1, "What are you wearing?", "پرسیدن درباره لباس پوشیده شده",
                "Ask 'What are you wearing?' Answer 'I'm wearing a [color] [item].'",
                "برای پرسیدن درباره لباس کسی می‌گوییم What are you wearing? و در جواب می‌گوییم I'm wearing ...",
                "What are you wearing? -> I'm wearing a green hat.",
                [("What are you wearing?", "چه لباسی پوشیده‌ای؟"),
                 ("I'm wearing a green hat.", "یک کلاه سبز پوشیده‌ام.")]),
        grammar("unit_04", 2, "What's he/she wearing?", "توصیف لباس دوستان",
                "Use 'What's she wearing? She's wearing...' Remember: no 'a' before plural clothes like pants or shoes!",
                "برای توصیف لباس دیگری می‌گوییم He's/She's wearing ... دقت کن قبل از لباس‌های جفت مثل pants و shoes کلمه a نمی‌آید!",
                "What's she wearing? -> She's wearing red pants.",
                [("What's she wearing? She's wearing red pants.", "او چه پوشیده؟ شلوار قرمز پوشیده است."),
                 ("He's wearing new boots.", "او چکمه‌های نو پوشیده است.")]),
    ]
    u4_dlg = [
        dialogue("unit_04", 1, "Ready for the Park", "آماده رفتن به پارک", [
            ("Dara", "It is cold today! What are you wearing?", "امروز هوا سرد است! چه پوشیده‌ای؟"),
            ("Laleh", "I'm wearing a red jacket and warm gloves.", "یک کاپشن قرمز و دستکش گرم پوشیده‌ام."),
            ("Dara", "Nice! I'm wearing my new blue boots.", "قشنگه! من چکمه‌های آبی نو پوشیده‌ام."),
        ])
    ]
    u4_phonics = {
        "sounds": "o, k, ck",
        "audioTextEn": "Letter O, letter K, and the C-K spelling. Example words: pot, kid, sock, kick, and neck.",
        "titleFa": "صداهای o, k, ck",
        "explanationFa": "حرف‌های k و ck صدای /k/ می‌دهند و حرف o در وسط کلمه صدای کوتاه /ɑː/ دارد.",
        "blendWords": [
            {"parts": "p-o-t", "word": "pot", "fa": "قابلمه / گلدان"},
            {"parts": "k-i-d", "word": "kid", "fa": "کودک"},
            {"parts": "s-o-ck", "word": "sock", "fa": "جوراب"},
            {"parts": "k-i-ck", "word": "kick", "fa": "شوت زدن"},
            {"parts": "n-e-ck", "word": "neck", "fa": "گردن"},
        ],
    }
    u4_clil = {
        "area": "Social Science",
        "titleEn": "Weather and Clothes",
        "titleFa": "علوم اجتماعی: آب‌وهوا و لباس",
        "summaryFa": "با توجه به هوای گرم (hot)، سرد (cold)، بارانی (wet) یا خشک (dry) لباس مناسب انتخاب می‌کنیم.",
        "keyWords": [
            {"en": "hot", "fa": "گرم"},
            {"en": "cold", "fa": "سرد"},
            {"en": "wet", "fa": "خیس / بارانی"},
            {"en": "dry", "fa": "خشک"},
        ],
    }
    u4_value = {
        "titleEn": "Respect All Cultures",
        "titleFa": "احترام به همه فرهنگ‌ها",
        "descriptionFa": "مردم فرهنگ‌های مختلف لباس‌های سنتی زیبا و رنگارنگ دارند که به همه آن‌ها احترام می‌گذاریم.",
        "practicePhraseEn": "Traditional clothes are beautiful!",
        "practicePhraseFa": "لباس‌های محلی خیلی زیبا هستند!",
    }
    u4_ex = generate_rich_exercises("unit_04", u4_vocab, u4_gram, u4_dlg, u4_phonics, u4_clil, [
        ("I am wearing a hat.", "من یک کلاه پوشیده‌ام."),
        ("She is wearing red pants.", "او شلوار قرمز پوشیده است."),
        ("Pipo checks the weather before going outside.", "پیپو قبل از بیرون رفتن آب‌وهوا را چک می‌کند."),
        ("What are you wearing today?", "امروز چه لباسی پوشیده‌ای؟"),
    ])
    units.append({
        "id": "unit_04",
        "order": 4,
        "unitNumber": 4,
        "code": "U4",
        "titleEn": "My Favorite Clothes",
        "titleFa": "لباس‌های مورد علاقه من",
        "subtitleFa": "لباس‌ها و کفش‌ها، نو و کهنه، آب‌وهوا و فرهنگ‌ها",
        "themeColorHex": "#EA580C",
        "accentColorHex": "#FB923C",
        "bookPagesRef": "pp. 44–55",
        "objectives": [
            {"en": "Name clothes and footwear accurately", "fa": "نام‌بردن انواع لباس و کفش"},
            {"en": "Ask and answer what people are wearing", "fa": "پرسش و پاسخ درباره لباس پوشیده‌شده"},
            {"en": "Match clothes to hot, cold, wet, and dry weather", "fa": "انتخاب لباس متناسب با آب‌وهوا"},
            {"en": "Blend phonics o, k, ck and appreciate cultural attire", "fa": "فونیکس o, k, ck و احترام به لباس‌های محلی"},
        ],
        "vocabulary": u4_vocab,
        "grammarPatterns": u4_gram,
        "dialogues": u4_dlg,
        "phonics": u4_phonics,
        "clil": u4_clil,
        "culture": {
            "titleEn": "Traditional Clothes Around the World",
            "titleFa": "لباس‌های سنتی در سراسر دنیا",
            "summaryFa": "از لباس‌های رنگارنگ محلی ایران تا گواتمالا، کنیا و فیلیپین، هر فرهنگ طرح و رنگ زیبای خودش را دارد.",
        },
        "values": u4_value,
        "story": {
            "titleEn": "The Rainy Day Boots",
            "titleFa": "چکمه‌های روز بارانی",
            "panels": [
                {"en": "Raindrops fall! The playground is wet.", "fa": "قطره‌های باران می‌بارد! حیاط خیس است."},
                {"en": "Pipo puts on his yellow boots and blue jacket.", "fa": "پیپو چکمه‌های زرد و کاپشن آبی‌اش را می‌پوشد."},
                {"en": "Splash! Pipo stays dry and happy.", "fa": "پیپو خشک و خوشحال می‌ماند!"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_04", "My Favorite Clothes", "لباس‌های مورد علاقه من", u4_vocab, u4_ex, u4_phonics, u4_clil, u4_value),
        "exercises": u4_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 5: Busy at Home
    # ------------------------------------------------------------------
    u5_vocab = [
        vocab("unit_05", "brushing my teeth", "مسواک زدن", "براشینگ مای تیت", "I am brushing my teeth.", "دارم مسواک می‌زنم.", "home_activities"),
        vocab("unit_05", "combing my hair", "شانه کردن مو", "کومینگ مای هِیر", "I am combing my hair.", "دارم موهایم را شانه می‌کنم.", "home_activities"),
        vocab("unit_05", "drawing", "نقاشی کشیدن", "درایینگ", "He is drawing a house.", "او دارد یک خانه نقاشی می‌کشد.", "home_activities"),
        vocab("unit_05", "drinking", "نوشیدن", "درینکینگ", "She is drinking water.", "او دارد آب می‌نوشد.", "home_activities"),
        vocab("unit_05", "eating", "غذا خوردن", "ایتینگ", "We are eating lunch.", "ما داریم ناهار می‌خوریم.", "home_activities"),
        vocab("unit_05", "making lunch", "درست کردن ناهار", "میکینگ لانچ", "Dad is making lunch.", "بابا دارد ناهار درست می‌کند.", "home_activities"),
        vocab("unit_05", "playing", "بازی کردن", "پلِیینگ", "They are playing a game.", "آن‌ها دارند بازی می‌کنند.", "home_activities"),
        vocab("unit_05", "reading", "خواندن", "ریدینگ", "She is reading a book.", "او دارد کتاب می‌خواند.", "home_activities"),
        vocab("unit_05", "taking a bath", "حمام کردن", "تیکینگ اِ بَث", "The puppy is taking a bath.", "توله سگ دارد حمام می‌کند.", "home_activities"),
        vocab("unit_05", "talking on the phone", "تلفن صحبت کردن", "تاکینگ آن دِ فُون", "Mom is talking on the phone.", "مامان دارد با تلفن صحبت می‌کند.", "home_activities"),
        vocab("unit_05", "washing", "شستن", "واشینگ", "I am washing my face.", "دارم صورتم را می‌شویم.", "home_activities"),
        vocab("unit_05", "kitchen", "آشپزخانه", "کیچِن", "Mom is in the kitchen.", "مامان در آشپزخانه است.", "rooms"),
        vocab("unit_05", "bedroom", "اتاق خواب", "بِدروم", "I am in the bedroom.", "من در اتاق خواب هستم.", "rooms"),
        vocab("unit_05", "bathroom", "حمام / سرویس بهداشتی", "بَثروم", "He is in the bathroom.", "او در حمام است.", "rooms"),
        vocab("unit_05", "living room", "اتاق نشیمن", "لیوینگ روم", "We are in the living room.", "ما در اتاق نشیمن هستیم.", "rooms"),
        vocab("unit_05", "dining room", "اتاق غذاخوری", "داینینگ روم", "Dad is in the dining room.", "بابا در اتاق غذاخوری است.", "rooms"),
    ]
    u5_gram = [
        grammar("unit_05", 1, "Where's...? He's/She's in the...", "پرسیدن مکان افراد در خانه",
                "Use 'Where's [name]?' (Where is = Where's). Answer 'He's/She's in the [room].'",
                "برای پرسیدن اینکه کسی در کدام اتاق است می‌گوییم Where's ...? و جواب می‌دهیم He's/She's in the ...",
                "Where's Ali? -> He's in the kitchen.",
                [("Where's Dylan? He's in the dining room.", "دیلن کجاست؟ در اتاق غذاخوری است."),
                 ("Where are you? I'm in the bedroom.", "کجایی؟ در اتاق خواب هستم.")]),
        grammar("unit_05", 2, "What are you doing? / I'm ...-ing", "گفتن درباره کار در حال انجام",
                "Add -ing to show what someone is doing right now!",
                "وقتی می‌خواهیم بگوییم همین الان چه کاری انجام می‌دهیم به آخر فعل ing اضافه می‌کنیم.",
                "What are you doing? -> I'm reading.",
                [("What are you doing? I'm reading.", "چه کار می‌کنی؟ دارم کتاب می‌خوانم."),
                 ("What's he doing? He's drawing.", "او چه کار می‌کند؟ دارد نقاشی می‌کشد.")]),
    ]
    u5_dlg = [
        dialogue("unit_05", 1, "Busy Morning at Home", "صبح پرمشغله در خانه", [
            ("Sara", "Where's Amir?", "امیر کجاست؟"),
            ("Mom", "He's in the living room.", "او در اتاق نشیمن است."),
            ("Sara", "What's he doing?", "دارد چه کار می‌کند؟"),
            ("Mom", "He's drawing a big house with shapes!", "دارد یک خانه بزرگ با شکل‌های هندسی نقاشی می‌کشد!"),
        ])
    ]
    u5_phonics = {
        "sounds": "u, f, ff",
        "audioTextEn": "Letter U, letter F, and the F-F spelling. Example words: run, sun, fun, off, and fog.",
        "titleFa": "صداهای u, f, ff",
        "explanationFa": "صدای کوتاه u (/ʌ/) مثل sun و صدای f و ff (/f/) مثل fun و off را تمرین کن!",
        "blendWords": [
            {"parts": "r-u-n", "word": "run", "fa": "دویدن"},
            {"parts": "s-u-n", "word": "sun", "fa": "خورشید"},
            {"parts": "f-u-n", "word": "fun", "fa": "سرگرمی / خوش‌گذرانی"},
            {"parts": "o-ff", "word": "off", "fa": "خاموش / جدا"},
            {"parts": "f-o-g", "word": "fog", "fa": "مه"},
        ],
    }
    u5_clil = {
        "area": "Art",
        "titleEn": "Shapes in Art",
        "titleFa": "هنر: شکل‌های هندسی",
        "summaryFa": "در نقاشی خانه و اشیای اطرافمان شکل‌های مربع (square)، دایره (circle)، مثلث (triangle) و مستطیل (rectangle) می‌بینیم.",
        "keyWords": [
            {"en": "square", "fa": "مربع"},
            {"en": "circle", "fa": "دایره"},
            {"en": "triangle", "fa": "مثلث"},
            {"en": "rectangle", "fa": "مستطیل"},
        ],
    }
    u5_value = {
        "titleEn": "Help at Home",
        "titleFa": "در خانه کمک کن",
        "descriptionFa": "مرتب کردن اتاق و کمک به شستن یا خشک کردن ظرف‌ها نشانه مسئولیت‌پذیری است.",
        "practicePhraseEn": "I am cleaning my room!",
        "practicePhraseFa": "من دارم اتاقم را مرتب می‌کنم!",
    }
    u5_ex = generate_rich_exercises("unit_05", u5_vocab, u5_gram, u5_dlg, u5_phonics, u5_clil, [
        ("He is in the kitchen.", "او در آشپزخانه است."),
        ("I am reading a book.", "من دارم کتاب می‌خوانم."),
        ("Pipo looks around the cozy home.", "پیپو نگاهی به خانه گرم و دنج می‌اندازد."),
        ("Where are you right now?", "همین الان کجایی؟"),
    ])
    units.append({
        "id": "unit_05",
        "order": 5,
        "unitNumber": 5,
        "code": "U5",
        "titleEn": "Busy at Home",
        "titleFa": "مشغله‌های خانه",
        "subtitleFa": "کارهای روزمره، اتاق‌های خانه، شکل‌های هندسی و خانه‌ها",
        "themeColorHex": "#D97706",
        "accentColorHex": "#FBBF24",
        "bookPagesRef": "pp. 56–67",
        "objectives": [
            {"en": "Describe daily home activities using -ing", "fa": "بیان فعالیت‌های روزمره در خانه"},
            {"en": "Name rooms of the house and ask Where's...?", "fa": "نام‌بردن اتاق‌ها و پرسیدن مکان افراد"},
            {"en": "Recognize shapes (square, circle, triangle, rectangle)", "fa": "شناخت شکل‌های هندسی به انگلیسی"},
            {"en": "Blend phonics u, f, ff and help with home chores", "fa": "تمرین صداهای u, f, ff و کمک در کارهای خانه"},
        ],
        "vocabulary": u5_vocab,
        "grammarPatterns": u5_gram,
        "dialogues": u5_dlg,
        "phonics": u5_phonics,
        "clil": u5_clil,
        "culture": {
            "titleEn": "Homes Around the World",
            "titleFa": "خانه‌های گوناگون در دنیا",
            "summaryFa": "مردم دنیا در خانه‌های متفاوتی زندگی می‌کنند: آپارتمان (apartment)، خانه قایقی (houseboat)، یورت (yurt) و فانوس دریایی (lighthouse)!",
        },
        "values": u5_value,
        "story": {
            "titleEn": "Pipo Draws a Shape House",
            "titleFa": "خانه هندسی پیپو",
            "panels": [
                {"en": "Pipo is in the living room drawing a house.", "fa": "پیپو در اتاق نشیمن دارد یک خانه می‌کشد."},
                {"en": "The roof is a triangle and the door is a rectangle.", "fa": "سقف مثلثی و در مستطیلی است."},
                {"en": "Then Pipo cleans up his crayons neatly!", "fa": "بعد پیپو مداد شمعی‌هایش را مرتب جمع می‌کند!"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_05", "Busy at Home", "مشغله‌های خانه", u5_vocab, u5_ex, u5_phonics, u5_clil, u5_value),
        "exercises": u5_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 6: On the Farm
    # ------------------------------------------------------------------
    u6_vocab = [
        vocab("unit_06", "cat", "گربه", "کَت", "The cat is sleeping.", "گربه خوابیده است.", "animals"),
        vocab("unit_06", "cow", "گاو", "کائو", "The cow is eating grass.", "گاو دارد علف می‌خورد.", "animals"),
        vocab("unit_06", "dog", "سگ", "داگ", "The dog is running fast.", "سگ تند می‌دود.", "animals"),
        vocab("unit_06", "duck", "اردک", "داک", "The duck is swimming.", "اردک دارد شنا می‌کند.", "animals"),
        vocab("unit_06", "frog", "قورباغه", "فراگ", "The frog is jumping high.", "قورباغه بالا می‌پرد.", "animals"),
        vocab("unit_06", "goat", "بز", "گُوت", "What is the goat doing? It is eating.", "بز چه کار می‌کند؟ دارد غذا می‌خورد.", "animals"),
        vocab("unit_06", "hen", "مرغ", "هِن", "The hens are running.", "مرغ‌ها دارند می‌دوند.", "animals"),
        vocab("unit_06", "horse", "اسب", "هورس", "The horse is jumping.", "اسب دارد می‌پرد.", "animals"),
        vocab("unit_06", "sheep", "گوسفند", "شیپ", "The white sheep is sleeping.", "گوسفند سفید خوابیده است.", "animals"),
        vocab("unit_06", "turtle", "لاک‌پشت", "تِرتِل", "The turtle is swimming slowly.", "لاک‌پشت آرام شنا می‌کند.", "animals"),
        vocab("unit_06", "flying", "پرواز کردن", "فلایینگ", "The duck is flying!", "اردک دارد پرواز می‌کند!", "actions"),
        vocab("unit_06", "jumping", "پریدن", "جامپینگ", "The frog is jumping!", "قورباغه دارد می‌پرد!", "actions"),
        vocab("unit_06", "running", "دویدن", "رانینگ", "The horses are running!", "اسب‌ها دارند می‌دوند!", "actions"),
        vocab("unit_06", "sleeping", "خوابیدن", "اسلیپینگ", "The cat is sleeping.", "گربه دارد می‌خوابد.", "actions"),
        vocab("unit_06", "swimming", "شنا کردن", "سوئیمینگ", "The ducks are swimming.", "اردک‌ها دارند شنا می‌کنند.", "actions"),
    ]
    u6_gram = [
        grammar("unit_06", 1, "What's the [animal] doing? It's...", "پرسیدن درباره کار یک حیوان",
                "For ONE animal, ask 'What's the goat doing?' and answer 'It's eating.'",
                "برای یک حیوان می‌پرسیم What's the ... doing? و با It's پاسخ می‌دهیم.",
                "What's the goat doing? -> It's eating.",
                [("What's the goat doing? It's eating.", "بز چه کار می‌کند؟ دارد می‌خورد."),
                 ("What's the duck doing? It's swimming.", "اردک چه کار می‌کند؟ دارد شنا می‌کند.")]),
        grammar("unit_06", 2, "What are the [animals] doing? They're...", "پرسیدن درباره چند حیوان",
                "For TWO OR MORE animals, ask 'What are the hens doing?' and answer 'They're running.'",
                "برای چند حیوان از What are the ... doing? و در جواب They're استفاده می‌کنیم.",
                "What are the hens doing? -> They're running.",
                [("What are the hens doing? They're running.", "مرغ‌ها چه کار می‌کنند؟ دارند می‌دوند."),
                 ("What are the frogs doing? They're jumping.", "قورباغه‌ها چه کار می‌کنند؟ دارند می‌پرند.")]),
    ]
    u6_dlg = [
        dialogue("unit_06", 1, "Sunny Farm Visit", "بازدید از مزرعه آفتابی", [
            ("Parsa", "Look at the pond! What's the duck doing?", "به برکه نگاه کن! اردک چه کار می‌کند؟"),
            ("Hana", "It's swimming! And look at the green frogs.", "دارد شنا می‌کند! و به قورباغه‌های سبز نگاه کن."),
            ("Parsa", "What are the frogs doing?", "قورباغه‌ها چه کار می‌کنند؟"),
            ("Hana", "They're jumping on the leaves!", "دارند روی برگ‌ها می‌پرند!"),
        ])
    ]
    u6_phonics = {
        "sounds": "r, h, j",
        "audioTextEn": "Letter names R, H, and J. Example words: red, hen, jet, hut, and jam.",
        "titleFa": "صداهای r, h, j",
        "explanationFa": "با صداهای r (/r/)، h (/h/) و j (/dʒ/) کلمه‌های کوتاه و شاد بساز!",
        "blendWords": [
            {"parts": "r-e-d", "word": "red", "fa": "قرمز"},
            {"parts": "h-e-n", "word": "hen", "fa": "مرغ"},
            {"parts": "j-e-t", "word": "jet", "fa": "هواپیمای جت"},
            {"parts": "h-u-t", "word": "hut", "fa": "کلبه"},
            {"parts": "j-a-m", "word": "jam", "fa": "مربا"},
        ],
    }
    u6_clil = {
        "area": "Social Science",
        "titleEn": "Baby Animals",
        "titleFa": "علوم اجتماعی: بچه حیوانات",
        "summaryFa": "بچه مرغ chick، بچه سگ puppy، بچه گربه kitten و بچه گاو calf نام دارد!",
        "keyWords": [
            {"en": "chick", "fa": "جوجه"},
            {"en": "puppy", "fa": "توله‌سگ"},
            {"en": "kitten", "fa": "بچه‌گربه"},
            {"en": "calf", "fa": "گوساله"},
        ],
    }
    u6_value = {
        "titleEn": "Be Nice to Animals",
        "titleFa": "با حیوانات مهربان باش",
        "descriptionFa": "به حیوانات غذا می‌دهیم، آب تمیز می‌گذاریم و با لطافت از آن‌ها مراقبت می‌کنیم.",
        "practicePhraseEn": "I am feeding the little chicks.",
        "practicePhraseFa": "من به جوجه‌های کوچک غذا می‌دهم.",
    }
    u6_ex = generate_rich_exercises("unit_06", u6_vocab, u6_gram, u6_dlg, u6_phonics, u6_clil, [
        ("The goat is eating.", "بز دارد غذا می‌خورد."),
        ("The hens are running.", "مرغ‌ها دارند می‌دوند."),
        ("Pipo visits a green sunny farm.", "پیپو به یک مزرعه سبز و آفتابی می‌رود."),
        ("What is the duck doing?", "اردک دارد چه کار می‌کند؟"),
    ])
    units.append({
        "id": "unit_06",
        "order": 6,
        "unitNumber": 6,
        "code": "U6",
        "titleEn": "On the Farm",
        "titleFa": "در مزرعه",
        "subtitleFa": "حیوانات مزرعه، فعالیت حیوانات، بچه حیوانات و مهربانی با حیوانات",
        "themeColorHex": "#16A34A",
        "accentColorHex": "#4ADE80",
        "bookPagesRef": "pp. 68–79",
        "objectives": [
            {"en": "Identify 10 farm animals and their actions", "fa": "شناخت حیوانات مزرعه و کارهای آن‌ها"},
            {"en": "Ask and answer with What's it doing? / What are they doing?", "fa": "پرسش و پاسخ درباره کار یک یا چند حیوان"},
            {"en": "Match baby animals (chick, puppy, kitten, calf)", "fa": "شناخت نام بچه حیوانات"},
            {"en": "Blend phonics r, h, j and care kindly for animals", "fa": "تمرین صداهای r, h, j و مهربانی با حیوانات"},
        ],
        "vocabulary": u6_vocab,
        "grammarPatterns": u6_gram,
        "dialogues": u6_dlg,
        "phonics": u6_phonics,
        "clil": u6_clil,
        "culture": {
            "titleEn": "Pets Around the World",
            "titleFa": "حیوانات خانگی در سراسر دنیا",
            "summaryFa": "کودکان در کشورهای گوناگون از حیوانات خانگی مثل گربه، سگ، پرنده و لاک‌پشت مراقبت می‌کنند.",
        },
        "values": u6_value,
        "story": {
            "titleEn": "Pipo Feeds the Chicks",
            "titleFa": "پیپو به جوجه‌ها دانه می‌دهد",
            "panels": [
                {"en": "Five yellow chicks run across the farmyard.", "fa": "پنج جوجه زرد در حیاط مزرعه می‌دوند."},
                {"en": "Pipo gently gives them clean water and seeds.", "fa": "پیپو با مهربانی به آن‌ها آب تمیز و دانه می‌دهد."},
                {"en": "Cheep, cheep! The happy chicks thank Pipo.", "fa": "جیک‌جیک! جوجه‌های شاد از پیپو تشکر می‌کنند."},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_06", "On the Farm", "در مزرعه", u6_vocab, u6_ex, u6_phonics, u6_clil, u6_value),
        "exercises": u6_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 7: Party Time
    # ------------------------------------------------------------------
    u7_vocab = [
        vocab("unit_07", "apple", "سیب", "اَپِل", "I have a red apple.", "من یک سیب قرمز دارم.", "food"),
        vocab("unit_07", "cake", "کیک", "کِیک", "We have birthday cake!", "ما کیک تولد داریم!", "food"),
        vocab("unit_07", "fruit", "میوه", "فروت", "Fruit is healthy and sweet.", "میوه سالم و شیرین است.", "food"),
        vocab("unit_07", "grapes", "انگور", "گرِیپس", "She has green grapes.", "او انگور سبز دارد.", "food"),
        vocab("unit_07", "hamburger", "همبرگر", "هَمبرگِر", "He has a hamburger.", "او یک همبرگر دارد.", "food"),
        vocab("unit_07", "hot dog", "هات‌داگ", "هات داگ", "I have a hot dog.", "من یک هات‌داگ دارم.", "food"),
        vocab("unit_07", "ice cream", "بستنی", "آیس کریم", "I like cold ice cream.", "من بستنی خنک دوست دارم.", "food"),
        vocab("unit_07", "juice", "آبمیوه", "جوس", "She has orange juice.", "او آب‌پرتقال دارد.", "food"),
        vocab("unit_07", "milk", "شیر", "میلک", "He has fresh milk.", "او شیر تازه دارد.", "food"),
        vocab("unit_07", "orange", "پرتقال", "اورِنج", "It is a sweet orange.", "این یک پرتقال شیرین است.", "food"),
        vocab("unit_07", "pizza", "پیتزا", "پیتزا", "We have pizza on Friday.", "روز جمعه پیتزا داریم.", "food"),
        vocab("unit_07", "salad", "سالاد", "سَلَد", "I have a fresh salad.", "من یک سالاد تازه دارم.", "food"),
        vocab("unit_07", "sandwich", "ساندویچ", "سَندویچ", "He has a cheese sandwich.", "او یک ساندویچ پنیر دارد.", "food"),
        vocab("unit_07", "Saturday", "شنبه", "سَتِردِی", "My party is on Saturday!", "جشن من روز شنبه است!", "days"),
        vocab("unit_07", "Monday", "دوشنبه", "ماندِی", "On Monday, I have fruit.", "دوشنبه میوه دارم.", "days"),
    ]
    u7_gram = [
        grammar("unit_07", 1, "What do you have? / I have...", "پرسیدن درباره خوراکی‌ها",
                "Ask 'What do you have?' Answer 'I have [food].'",
                "برای پرسیدن اینکه چه خوراکی داری می‌گوییم What do you have? و پاسخ می‌دهیم I have ...",
                "What do you have? -> I have salad and juice.",
                [("What do you have?", "تو چه خوراکی داری؟"),
                 ("I have salad.", "من سالاد دارم.")]),
        grammar("unit_07", 2, "What does he/she have? / She has...", "استفاده از has برای او",
                "With he or she, use 'does' in the question and 'has' in the answer!",
                "برای he و she در سؤال does و در جواب has می‌آوریم (نه have).",
                "What does she have? -> She has milk.",
                [("What does she have? She has milk.", "او چه دارد؟ شیر دارد."),
                 ("What does he have? He has pizza.", "او چه دارد؟ پیتزا دارد.")]),
    ]
    u7_dlg = [
        dialogue("unit_07", 1, "Birthday Table", "میز جشن تولد", [
            ("Nima", "Happy birthday! What do you have on your plate?", "تولدت مبارک! در بشقابت چه داری؟"),
            ("Setareh", "I have pizza and salad! What does Ali have?", "من پیتزا و سالاد دارم! علی چه دارد؟"),
            ("Nima", "He has juice and a big piece of cake!", "او آبمیوه و یک تکه بزرگ کیک دارد!"),
        ])
    ]
    u7_phonics = {
        "sounds": "l, ll, v, w",
        "audioTextEn": "Letter L, double L, letter V, and letter W. Example words: bell, vet, win, van, and tall.",
        "titleFa": "صداهای l, ll, v, w",
        "explanationFa": "صداهای l و ll (/l/) مثل bell، صدای v (/v/) مثل vet و w (/w/) مثل win را تمرین کن!",
        "blendWords": [
            {"parts": "b-e-ll", "word": "bell", "fa": "زنگ"},
            {"parts": "v-e-t", "word": "vet", "fa": "دامپزشک"},
            {"parts": "w-i-n", "word": "win", "fa": "برنده شدن"},
            {"parts": "v-a-n", "word": "van", "fa": "ون"},
            {"parts": "t-a-ll", "word": "tall", "fa": "قدبلند"},
        ],
    }
    u7_clil = {
        "area": "Life Science",
        "titleEn": "Sweet and Salty Foods",
        "titleFa": "علوم زیستی: خوراکی‌های شیرین و شور",
        "summaryFa": "بعضی خوراکی‌ها شیرین (sweet) مثل شکلات و کوکی، و بعضی شور (salty) مثل چیپس و سیب‌زمینی سرخ‌کرده هستند.",
        "keyWords": [
            {"en": "sweet", "fa": "شیرین"},
            {"en": "salty", "fa": "شور"},
            {"en": "chocolate", "fa": "شکلات"},
            {"en": "chips", "fa": "چیپس"},
        ],
    }
    u7_value = {
        "titleEn": "Celebrate Together",
        "titleFa": "با هم جشن بگیریم",
        "descriptionFa": "جشن گرفتن با خانواده و دوستان و تشکر کردن برای هدیه‌ها لحظه‌های قشنگی می‌سازد.",
        "practicePhraseEn": "Happy birthday! Thanks for coming!",
        "practicePhraseFa": "تولدت مبارک! ممنون که آمدی!",
    }
    u7_ex = generate_rich_exercises("unit_07", u7_vocab, u7_gram, u7_dlg, u7_phonics, u7_clil, [
        ("I have salad and juice.", "من سالاد و آبمیوه دارم."),
        ("She has milk and cake.", "او شیر و کیک دارد."),
        ("Pipo decorates the bright birthday party table.", "پیپو میز جشن تولد رنگارنگ را تزئین می‌کند."),
        ("What does he have today?", "او امروز چه خوراکی دارد؟"),
    ])
    units.append({
        "id": "unit_07",
        "order": 7,
        "unitNumber": 7,
        "code": "U7",
        "titleEn": "Party Time",
        "titleFa": "وقت جشن",
        "subtitleFa": "غذاها و نوشیدنی‌ها، روزهای هفته، مزه‌های شیرین و شور",
        "themeColorHex": "#DB2777",
        "accentColorHex": "#F472B6",
        "bookPagesRef": "pp. 84–95",
        "objectives": [
            {"en": "Name party foods, drinks, and days of the week", "fa": "نام‌بردن خوراکی‌ها، نوشیدنی‌ها و روزهای هفته"},
            {"en": "Use have / has in questions and answers", "fa": "کاربرد درست have و has در پرسش و پاسخ"},
            {"en": "Distinguish sweet and salty foods", "fa": "تشخیص خوراکی‌های شیرین و شور"},
            {"en": "Blend phonics l, ll, v, w", "fa": "ترکیب صداهای l, ll, v, w"},
        ],
        "vocabulary": u7_vocab,
        "grammarPatterns": u7_gram,
        "dialogues": u7_dlg,
        "phonics": u7_phonics,
        "clil": u7_clil,
        "culture": {
            "titleEn": "Birthday Food Around the World",
            "titleFa": "غذاهای تولد در سراسر دنیا",
            "summaryFa": "در کشورهای مختلف مردم در روز تولد خوراکی‌های ویژه مثل کیک، پای، سوپ نودل یا شیرینی می‌خورند!",
        },
        "values": u7_value,
        "story": {
            "titleEn": "Pipo's Saturday Picnic Party",
            "titleFa": "جشن شنبه پیپو",
            "panels": [
                {"en": "Today is Saturday! Pipo's friends arrive.", "fa": "امروز شنبه است! دوستان پیپو می‌رسند."},
                {"en": "They enjoy apples, salad, pizza, and orange juice.", "fa": "آن‌ها از سیب، سالاد، پیتزا و آب‌پرتقال لذت می‌برند."},
                {"en": "'What a wonderful celebration!' cheers Pipo.", "fa": "پیپو با خوشحالی می‌گوید: «چه جشن فوق‌العاده‌ای!»"},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_07", "Party Time", "وقت جشن", u7_vocab, u7_ex, u7_phonics, u7_clil, u7_value),
        "exercises": u7_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 8: Fun and Games
    # ------------------------------------------------------------------
    u8_vocab = [
        vocab("unit_08", "ball", "توپ", "بال", "The ball is in the toy box.", "توپ داخل جعبه اسباب‌بازی است.", "toys"),
        vocab("unit_08", "bike", "دوچرخه", "بایک", "My new bike is blue.", "دوچرخه نوِ من آبی است.", "toys"),
        vocab("unit_08", "blocks", "آجرهای خانه‌سازی", "بلاکس", "The blocks are under the desk.", "آجرهای خانه‌سازی زیر میز هستند.", "toys"),
        vocab("unit_08", "cars", "ماشین‌های اسباب‌بازی", "کارز", "Two red cars are on the shelf.", "دو ماشین قرمز روی قفسه هستند.", "toys"),
        vocab("unit_08", "doll", "عروسک", "دال", "The doll is on the couch.", "عروسک روی مبل است.", "toys"),
        vocab("unit_08", "game", "بازی فکری", "گِیم", "Let us play a board game!", "بیا بازی رومیزی انجام بدهیم!", "toys"),
        vocab("unit_08", "plane", "هواپیما", "پلِین", "The plane is on the table.", "هواپیما روی میز است.", "toys"),
        vocab("unit_08", "puppet", "عروسک نمایشی", "پاپِت", "My puppet can talk!", "عروسک نمایشی من می‌تواند حرف بزند!", "toys"),
        vocab("unit_08", "skates", "اسکیت", "اسکِیتس", "My skates are under the table.", "اسکیت‌های من زیر میز هستند.", "toys"),
        vocab("unit_08", "train", "قطار", "ترِین", "The toy train is fast.", "قطار اسباب‌بازی سریع است.", "toys"),
        vocab("unit_08", "action figure", "اکشن فیگور", "اَکشِن فیگِر", "The action figure is on the shelf.", "اکشن فیگور روی قفسه است.", "toys"),
        vocab("unit_08", "stuffed animals", "عروسک‌های پولیشی", "استافت اَنیمالز", "My stuffed animals are soft.", "عروسک‌های پولیشی من نرم هستند.", "toys"),
        vocab("unit_08", "couch", "مبل", "کائوچ", "Sit on the soft couch.", "روی مبل نرم بنشین.", "furniture"),
        vocab("unit_08", "shelf", "قفسه / طاقچه", "شِلف", "Put the books on the shelf.", "کتاب‌ها را روی قفسه بگذار.", "furniture"),
        vocab("unit_08", "table", "میز", "تِیبِل", "The puzzle is on the table.", "پازل روی میز است.", "furniture"),
        vocab("unit_08", "toy box", "جعبه اسباب‌بازی", "توی باکس", "Put the ball in the toy box.", "توپ را در جعبه اسباب‌بازی بگذار.", "furniture"),
    ]
    u8_gram = [
        grammar("unit_08", 1, "Where's...? It's in / on / under...", "گفتن جای یک اسباب‌بازی",
                "Use 'in' (inside), 'on' (on top of), and 'under' (below) to tell where one toy is.",
                "با in (داخل)، on (روی) و under (زیر) جای دقیق یک اسباب‌بازی را می‌گوییم.",
                "Where's the ball? -> It's in the toy box.",
                [("Where's the ball? It's in the toy box.", "توپ کجاست؟ داخل جعبه اسباب‌بازی است."),
                 ("It's on the shelf.", "روی قفسه است.")]),
        grammar("unit_08", 2, "Where are...? They're under...", "گفتن جای چند اسباب‌بازی",
                "For plural toys like blocks or cars, ask 'Where are...?' and answer 'They're...'",
                "برای چند اسباب‌بازی مثل blocks می‌پرسیم Where are ...? و جواب می‌دهیم They're ...",
                "Where are the blocks? -> They're under the desk.",
                [("Where are the blocks? They're under the desk.", "آجرهای خانه‌سازی کجا هستند؟ زیر میز هستند."),
                 ("Where are the cars? They're on the table.", "ماشین‌ها کجا هستند؟ روی میز هستند.")]),
    ]
    u8_dlg = [
        dialogue("unit_08", 1, "Let's Share Toys!", "بیا اسباب‌بازی‌ها را شریک شویم!", [
            ("Raha", "Where's your blue plane?", "هواپیمای آبی‌ات کجاست؟"),
            ("Sina", "It's on the shelf! Here's my plane. Let's share.", "روی قفسه است! بفرما هواپیمای من. بیا شریک شویم."),
            ("Raha", "OK! Thank you! Where are the blocks?", "باشه! ممنون! آجرهای خانه‌سازی کجایند؟"),
            ("Sina", "They're in the toy box under the table.", "داخل جعبه اسباب‌بازی زیر میز هستند."),
        ])
    ]
    u8_phonics = {
        "sounds": "qu, x, y",
        "audioTextEn": "The Q-U spelling, letter X, and letter Y. Example words: box, fox, six, yes, and quick.",
        "titleFa": "صداهای qu, x, y",
        "explanationFa": "ترکیب qu صدای /kw/ (مثل quick)، حرف x صدای /ks/ (مثل box) و y صدای /j/ (مثل yes) دارد.",
        "blendWords": [
            {"parts": "b-o-x", "word": "box", "fa": "جعبه"},
            {"parts": "f-o-x", "word": "fox", "fa": "روباه"},
            {"parts": "s-i-x", "word": "six", "fa": "عدد شش"},
            {"parts": "y-e-s", "word": "yes", "fa": "بله"},
            {"parts": "qu-i-ck", "word": "quick", "fa": "سریع"},
        ],
    }
    u8_clil = {
        "area": "Math",
        "titleEn": "Counting 11 to 20",
        "titleFa": "ریاضی: شمارش ۱۱ تا ۲۰",
        "summaryFa": "حالا می‌توانیم اسباب‌بازی‌ها را از یازده (eleven) تا بیست (twenty) بشماریم!",
        "keyWords": [
            {"en": "eleven", "fa": "یازده (۱۱)"},
            {"en": "twelve", "fa": "دوازده (۱۲)"},
            {"en": "fifteen", "fa": "پانزده (۱۵)"},
            {"en": "twenty", "fa": "بیست (۲۰)"},
        ],
    }
    u8_value = {
        "titleEn": "Share Your Toys",
        "titleFa": "اسباب‌بازی‌هایت را شریک شو",
        "descriptionFa": "وقتی اسباب‌بازی‌هایمان را با دوستانمان شریک می‌شویم بازی خیلی خوش‌تر می‌گذرد.",
        "practicePhraseEn": "Here's my toy. Let's share!",
        "practicePhraseFa": "بفرما اسباب‌بازی من. بیا با هم بازی کنیم!",
    }
    u8_ex = generate_rich_exercises("unit_08", u8_vocab, u8_gram, u8_dlg, u8_phonics, u8_clil, [
        ("The ball is on the shelf.", "توپ روی قفسه است."),
        ("The blocks are under the table.", "آجرهای خانه‌سازی زیر میز هستند."),
        ("Pipo looks for his missing toy train.", "پیپو دنبال قطار اسباب‌بازی گمشده‌اش می‌گردد."),
        ("Where is the yellow doll?", "عروسک زرد کجاست؟"),
    ])
    units.append({
        "id": "unit_08",
        "order": 8,
        "unitNumber": 8,
        "code": "U8",
        "titleEn": "Fun and Games",
        "titleFa": "سرگرمی و بازی",
        "subtitleFa": "اسباب‌بازی‌ها، وسایل اتاق، حروف اضافه مکان و شمارش ۱۱ تا ۲۰",
        "themeColorHex": "#0284C7",
        "accentColorHex": "#38BDF8",
        "bookPagesRef": "pp. 96–107",
        "objectives": [
            {"en": "Name toys and bedroom furniture", "fa": "نام‌بردن اسباب‌بازی‌ها و وسایل اتاق"},
            {"en": "Use in, on, and under to locate objects", "fa": "استفاده از in, on, under برای بیان مکان"},
            {"en": "Count objects from 11 to 20", "fa": "شمارش از ۱۱ تا ۲۰ به انگلیسی"},
            {"en": "Blend phonics qu, x, y and practice sharing", "fa": "تمرین صداهای qu, x, y و شریک شدن اسباب‌بازی"},
        ],
        "vocabulary": u8_vocab,
        "grammarPatterns": u8_gram,
        "dialogues": u8_dlg,
        "phonics": u8_phonics,
        "clil": u8_clil,
        "culture": {
            "titleEn": "Kites Around the World",
            "titleFa": "بادبادک‌ها در سراسر دنیا",
            "summaryFa": "کودکان در آسیا و سراسر جهان بادبادک‌های رنگی به شکل ماهی، پروانه و پرنده در آسمان پرواز می‌دهند!",
        },
        "values": u8_value,
        "story": {
            "titleEn": "Where Is the Red Train?",
            "titleFa": "قطار قرمز کجاست؟",
            "panels": [
                {"en": "Pipo looks on the shelf. No red train!", "fa": "پیپو روی قفسه را می‌گردد. قطار قرمز نیست!"},
                {"en": "Pipo checks under the couch. Found it!", "fa": "پیپو زیر مبل را نگاه می‌کند. پیدایش کرد!"},
                {"en": "Pipo shares the train with his friend.", "fa": "پیپو قطار را با دوستش شریک می‌شود."},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_08", "Fun and Games", "سرگرمی و بازی", u8_vocab, u8_ex, u8_phonics, u8_clil, u8_value),
        "exercises": u8_ex,
        "gameIds": ALL_GAME_IDS,
    })

    # ------------------------------------------------------------------
    # UNIT 9: Play Time
    # ------------------------------------------------------------------
    u9_vocab = [
        vocab("unit_09", "catching", "گرفتن (توپ)", "کَچینگ", "He is catching the ball.", "او دارد توپ را می‌گیرد.", "play_actions"),
        vocab("unit_09", "dancing", "رقصیدن", "دَنسینگ", "Are they dancing? Yes, they are.", "آیا دارند می‌رقصند؟ بله.", "play_actions"),
        vocab("unit_09", "hitting", "ضربه زدن", "هیتینگ", "She is hitting the ball.", "او دارد به توپ ضربه می‌زند.", "play_actions"),
        vocab("unit_09", "jumping", "پریدن", "جامپینگ", "I am jumping rope!", "من دارم طناب می‌زنم!", "play_actions"),
        vocab("unit_09", "kicking", "شوت زدن", "کیکینگ", "He is kicking the soccer ball.", "او دارد توپ فوتبال را شوت می‌زند.", "play_actions"),
        vocab("unit_09", "riding", "دوچرخه‌سواری کردن", "رایدینگ", "She is riding her bike.", "او دارد دوچرخه‌سواری می‌کند.", "play_actions"),
        vocab("unit_09", "running", "دویدن", "رانینگ", "We are running in the park.", "ما در پارک می‌دویم.", "play_actions"),
        vocab("unit_09", "singing", "آواز خواندن", "سینگینگ", "Is she singing? Yes, she is.", "آیا او دارد آواز می‌خواند؟ بله.", "play_actions"),
        vocab("unit_09", "skating", "اسکیت بازی کردن", "اسکِیتینگ", "They are skating together.", "آن‌ها با هم اسکیت بازی می‌کنند.", "play_actions"),
        vocab("unit_09", "throwing", "پرتاب کردن", "ثروینگ", "I am throwing the ball.", "من دارم توپ را پرتاب می‌کنم.", "play_actions"),
        vocab("unit_09", "rock", "سنگ", "راک", "Rock breaks scissors!", "سنگ قیچی را می‌شکند!", "games"),
        vocab("unit_09", "paper", "کاغذ", "پِیپِر", "Paper covers rock!", "کاغذ سنگ را می‌پوشاند!", "games"),
        vocab("unit_09", "scissors", "قیچی", "سیزِرز", "Scissors cut paper!", "قیچی کاغذ را می‌برد!", "games"),
    ]
    u9_gram = [
        grammar("unit_09", 1, "Is he/she ...-ing? Yes/No", "سؤال بله/خیر برای یک نفر",
                "Put 'Is' first to ask a Yes/No question for one person.",
                "برای پرسیدن سؤال بله/خیر درباره یک نفر، Is را اول جمله می‌آوریم.",
                "Is she singing? -> Yes, she is. / No, she isn't.",
                [("Is she singing? Yes, she is.", "آیا او دارد آواز می‌خواند؟ بله."),
                 ("Is he running? No, he isn't.", "آیا او دارد می‌دود؟ نه.")]),
        grammar("unit_09", 2, "Are they ...-ing? Yes/No", "سؤال بله/خیر برای چند نفر",
                "Put 'Are' first to ask about two or more people.",
                "برای پرسیدن درباره دو نفر یا بیشتر، Are را اول جمله می‌آوریم.",
                "Are they dancing? -> Yes, they are. / No, they aren't.",
                [("Are they dancing? No, they aren't.", "آیا دارند می‌رقصند؟ نه."),
                 ("Are they kicking the ball? Yes, they are.", "آیا دارند توپ را شوت می‌زنند؟ بله.")]),
    ]
    u9_dlg = [
        dialogue("unit_09", 1, "Playground Fun!", "شادی در زمین بازی!", [
            ("Omid", "Look at Sara! Is she riding her bike?", "به سارا نگاه کن! آیا دارد دوچرخه‌سواری می‌کند؟"),
            ("Nava", "No, she isn't. She's jumping rope!", "نه! دارد طناب می‌زند!"),
            ("Omid", "And what about Ali and Reza? Are they kicking the ball?", "علی و رضا چطور؟ آیا دارند توپ شوت می‌زنند؟"),
            ("Nava", "Yes, they are! Let's play too!", "بله! بیا ما هم بازی کنیم!"),
        ])
    ]
    u9_phonics = {
        "sounds": "ss, z, zz",
        "audioTextEn": "The S-S spelling, letter Z, and the Z-Z spelling. Example words: zip, buzz, fizz, miss, and zap.",
        "titleFa": "صداهای ss, z, zz",
        "explanationFa": "دو حرف ss صدای /s/ (مثل miss) و حرف‌های z و zz صدای /z/ (مثل zip و buzz) می‌دهند.",
        "blendWords": [
            {"parts": "z-i-p", "word": "zip", "fa": "زیپ"},
            {"parts": "b-u-zz", "word": "buzz", "fa": "وزوز زنبور"},
            {"parts": "f-i-zz", "word": "fizz", "fa": "گاز نوشیدنی"},
            {"parts": "m-i-ss", "word": "miss", "fa": "از دست دادن / دلتنگ شدن"},
            {"parts": "z-a-p", "word": "zap", "fa": "جرقه سریع"},
        ],
    }
    u9_clil = {
        "area": "Physical Education",
        "titleEn": "Playground Games",
        "titleFa": "ورزش: بازی‌های حیاط مدرسه",
        "summaryFa": "بازی‌هایی مثل لی‌لی (hopscotch)، طناب‌بازی (jump rope) و گرگم‌به‌هوا (tag) بدن ما را قوی و شاداب می‌کنند.",
        "keyWords": [
            {"en": "hopscotch", "fa": "بازی لی‌لی"},
            {"en": "jump rope", "fa": "طناب‌بازی"},
            {"en": "tag", "fa": "بازی گرگم‌به‌هوا"},
            {"en": "exercise", "fa": "ورزش"},
        ],
    }
    u9_value = {
        "titleEn": "Take Care of Your Body",
        "titleFa": "مراقب بدنت باش",
        "descriptionFa": "ورزش کردن، دویدن، پریدن، آب خوردن و خواب خوب به ما کمک می‌کند سالم و پرانرژی بمانیم.",
        "practicePhraseEn": "Running and jumping keep my body strong!",
        "practicePhraseFa": "دویدن و پریدن بدن من را قوی نگه می‌دارد!",
    }
    u9_ex = generate_rich_exercises("unit_09", u9_vocab, u9_gram, u9_dlg, u9_phonics, u9_clil, [
        ("Is she singing now?", "آیا او الان آواز می‌خواند؟"),
        ("They are kicking the ball.", "آن‌ها دارند توپ را شوت می‌زنند."),
        ("Pipo plays happily in the sunny school playground.", "پیپو در حیاط آفتابی مدرسه با شادی بازی می‌کند."),
        ("Are they dancing together?", "آیا آن‌ها با هم می‌رقصند؟"),
    ])
    units.append({
        "id": "unit_09",
        "order": 9,
        "unitNumber": 9,
        "code": "U9",
        "titleEn": "Play Time",
        "titleFa": "زمان بازی",
        "subtitleFa": "افعال حرکتی، پرسش‌های بله/خیر، بازی‌های ورزشی و سنگ‌کاغذقیچی",
        "themeColorHex": "#4F46E5",
        "accentColorHex": "#818CF8",
        "bookPagesRef": "pp. 108–119",
        "objectives": [
            {"en": "Name 10 active play words", "fa": "نام‌بردن ۱۰ فعل حرکتی بازی و ورزش"},
            {"en": "Ask and answer Is she...? / Are they...?", "fa": "پرسش و پاسخ بله/خیر درباره فعالیت‌ها"},
            {"en": "Play Rock, Paper, Scissors in English", "fa": "شناخت بازی سنگ‌کاغذقیچی به انگلیسی"},
            {"en": "Blend phonics ss, z, zz and stay active", "fa": "تمرین صداهای ss, z, zz و مراقبت از سلامت بدن"},
        ],
        "vocabulary": u9_vocab,
        "grammarPatterns": u9_gram,
        "dialogues": u9_dlg,
        "phonics": u9_phonics,
        "clil": u9_clil,
        "culture": {
            "titleEn": "Same Game, Different Name!",
            "titleFa": "یک بازی، نام‌های گوناگون!",
            "summaryFa": "بازی «سنگ، کاغذ، قیچی» در سراسر دنیا بازی می‌شود؛ از ایران و ژاپن تا شیلی و آمریکا!",
        },
        "values": u9_value,
        "story": {
            "titleEn": "The Big Playground Day",
            "titleFa": "روز بزرگ بازی در حیاط",
            "panels": [
                {"en": "Pipo is throwing and catching a bright red ball.", "fa": "پیپو یک توپ قرمز روشن را پرتاب می‌کند و می‌گیرد."},
                {"en": "'Is Pipo skating?' asks his friend. 'No, he's jumping!'", "fa": "دوستش می‌پرسد: «آیا پیپو اسکیت بازی می‌کند؟» «نه، دارد می‌پرد!»"},
                {"en": "After play time, Pipo drinks cool water.", "fa": "بعد از بازی، پیپو آب خنک می‌نوشد."},
            ],
            "sourceTag": "EXTRA_PRACTICE",
        },
        "lessons": build_standard_lessons("unit_09", "Play Time", "زمان بازی", u9_vocab, u9_ex, u9_phonics, u9_clil, u9_value),
        "exercises": u9_ex,
        "gameIds": ALL_GAME_IDS,
    })

    return units


def build_checkpoints(units_by_id):
    def make_cp(cp_id, num, title_en, title_fa, covered_ids, book_pages):
        covered = [units_by_id[uid] for uid in covered_ids]
        cp_exercises = []
        idx = 1
        # Pick varied exercises across all 3 covered units: Vocab, Sentence, Listening, Matching, Reading, Writing, Mixed Challenge
        pick_indices = [0, 3, 2, 8, 9, 6, 12, 17, 19]
        for u in covered:
            for pi in pick_indices[:3]:
                src = u["exercises"][pi]
                copied = dict(src)
                copied["id"] = f"{cp_id}_ex_{idx:02d}"
                copied["unitId"] = cp_id
                copied["sourceTag"] = "CORE_CURRICULUM"
                cp_exercises.append(copied)
                idx += 1
        # Add 3 mixed cross-unit challenge exercises
        u0, u1, u2 = covered[0], covered[1], covered[2]
        cp_exercises.append(ex(
            cp_id, idx, "WORD_MATCHING",
            "Match words from all three units!",
            "واژگان هر سه واحد را با معنی فارسی آن‌ها تطبیق بده!",
            [u0["vocabulary"][0]["wordEn"], u1["vocabulary"][0]["wordEn"], u2["vocabulary"][0]["wordEn"]],
            f"{u0['vocabulary'][0]['wordEn']}={u0['vocabulary'][0]['meaningFa']}|{u1['vocabulary'][0]['wordEn']}={u1['vocabulary'][0]['meaningFa']}|{u2['vocabulary'][0]['wordEn']}={u2['vocabulary'][0]['meaningFa']}",
            "آفرین! مرور ترکیبی هر سه واحد را عالی انجام دادی.",
            "هر کلمه از یکی از سه واحد قبلی است.",
            "MEDIUM", None, None,
            pairs=[
                {"left": u0["vocabulary"][0]["wordEn"], "right": u0["vocabulary"][0]["meaningFa"], "imageKey": u0["vocabulary"][0]["imageKey"]},
                {"left": u1["vocabulary"][0]["wordEn"], "right": u1["vocabulary"][0]["meaningFa"], "imageKey": u1["vocabulary"][0]["imageKey"]},
                {"left": u2["vocabulary"][0]["wordEn"], "right": u2["vocabulary"][0]["meaningFa"], "imageKey": u2["vocabulary"][0]["imageKey"]},
            ],
            source="CORE_CURRICULUM",
        ))
        idx += 1
        cp_exercises.append(ex(
            cp_id, idx, "LISTENING_QUIZ",
            "Checkpoint Listening: Pick the word you hear.",
            "شنیداری ارزیابی: به صدا گوش بده و کلمه درست را انتخاب کن.",
            [u1["vocabulary"][2]["wordEn"], u0["vocabulary"][2]["wordEn"], u2["vocabulary"][2]["wordEn"], u1["vocabulary"][3]["wordEn"]],
            u1["vocabulary"][2]["wordEn"],
            f"کلمه درست «{u1['vocabulary'][2]['wordEn']}» ({u1['vocabulary'][2]['meaningFa']}) بود.",
            "دوباره گوش بده و به صدای اول کلمه دقت کن.",
            "MEDIUM", u1["vocabulary"][2]["audioAsset"], None,
            source="CORE_CURRICULUM",
            audio_text_en=u1["vocabulary"][2]["wordEn"],
            answer_audio_asset=u1["vocabulary"][2]["exampleAudioAsset"],
            answer_audio_text_en=u1["vocabulary"][2]["exampleEn"],
        ))
        idx += 1
        cp_word = u2["vocabulary"][1]
        cp_clean_letters = [ch for ch in cp_word["wordEn"].lower() if ch.isalpha()]
        cp_exercises.append(ex(
            cp_id, idx, "SPELLING_PRACTICE",
            f"Final Checkpoint Spelling: Spell \"{cp_word['meaningFa']}\".",
            f"چالش نهایی {title_fa}: حروف کلمه انگلیسی «{cp_word['meaningFa']}» را مرتب کن.",
            scramble_tiles(cp_clean_letters, f"{cp_id}_final"),
            "".join(cp_clean_letters),
            f"عالی! املای درست «{cp_word['wordEn']}» است.",
            f"با حرف «{cp_word['wordEn'][0].upper()}» شروع می‌شود.",
            "HARD", None, cp_word["imageKey"],
            source="EXTRA_PRACTICE",
            answer_audio_asset=cp_word["audioAsset"],
            answer_audio_text_en=cp_word["wordEn"],
        ))

        return {
            "id": cp_id,
            "checkpointNumber": num,
            "titleEn": title_en,
            "titleFa": title_fa,
            "coveredUnitIds": covered_ids,
            "bookPagesRef": book_pages,
            "canDoStatements": [
                {"en": obj["en"], "fa": obj["fa"]}
                for u in covered for obj in u["objectives"][:2]
            ],
            "exercises": cp_exercises,
        }

    return [
        make_cp("checkpoint_01", 1, "Checkpoint 1 (Units 1–3)", "ارزیابی اول (واحدهای ۱ تا ۳)", ["unit_01", "unit_02", "unit_03"], "pp. 40–43"),
        make_cp("checkpoint_02", 2, "Checkpoint 2 (Units 4–6)", "ارزیابی دوم (واحدهای ۴ تا ۶)", ["unit_04", "unit_05", "unit_06"], "pp. 80–83"),
        make_cp("checkpoint_03", 3, "Checkpoint 3 (Units 7–9)", "ارزیابی سوم (واحدهای ۷ تا ۹)", ["unit_07", "unit_08", "unit_09"], "pp. 120–123"),
    ]


def build_starters():
    """Original Cambridge Pre A1 Starters-aligned practice (non-copyrighted)."""
    return {
        "id": "starters_practice",
        "titleEn": "Pre A1 Starters Practice",
        "titleFa": "تمرین آزمون کمبریج (Pre A1 Starters)",
        "disclaimerFa": "این بخش تمرین مستقل و هم‌سطح قالب آزمون Cambridge Pre A1 Starters است و هیچ سؤال کپی‌رایت‌شده رسمی بازنشر نشده است. در این آزمون مردودی وجود ندارد و کودک بین ۱ تا ۵ سپر افتخار (Shields) دریافت می‌کند!",
        "papers": [
            {
                "id": "starters_listening",
                "titleEn": "Listening Practice (4 Parts)",
                "titleFa": "تمرین شنیداری (۴ بخش)",
                "descriptionFa": "تشخیص اسم، عدد، تصویر درست و رنگ‌ها با شنیدن صدای انگلیسی واضح",
                "maxShields": 5,
                "exercises": [
                    ex("starters_l", 1, "LISTENING_QUIZ", "Part 1 — Listen: Who is wearing the green hat?", "بخش ۱ — گوش بده: چه کسی کلاه سبز پوشیده است؟", ["Tom", "Anna", "Ben"], "Tom", "در فایل صوتی گفته شد: Tom is wearing a green hat today.", "به نام و رنگ کلاه دقت کن.", "EASY", "audio/starters_l_01.ogg", "hat", source="EXTRA_PRACTICE", audio_text_en="Look at Tom! Tom is wearing a green hat today."),
                    ex("starters_l", 2, "LISTENING_QUIZ", "Part 2 — Listen for the number: How many pencils does Sara have?", "بخش ۲ — گوش بده: سارا چند مداد دارد؟", ["3", "5", "8"], "5", "سارا پنج (five) مداد دارد.", "عدد ۵ به انگلیسی five است.", "EASY", "audio/starters_l_02.ogg", "pencil", source="EXTRA_PRACTICE", audio_text_en="Sara has five yellow pencils on her desk."),
                    ex("starters_l", 3, "LISTENING_QUIZ", "Part 3 — Listen and pick the animal on the farm.", "بخش ۳ — گوش بده و حیوان درست را انتخاب کن.", ["duck", "horse", "frog"], "duck", "در جمله گفته شد: The brown duck is swimming in the pond.", "این حیوان در برکه شنا می‌کند.", "EASY", "audio/starters_l_03.ogg", None, source="EXTRA_PRACTICE", audio_text_en="Look at the sunny farm! The little brown duck is swimming in the pond."),
                    ex("starters_l", 4, "LISTENING_QUIZ", "Part 3 — What is Pipo having at the party?", "بخش ۳ — پیپو در جشن چه خوراکی دارد؟", ["cake", "salad", "milk"], "cake", "پیپو در جشن تولد کیک (cake) دارد.", "یک خوراکی شیرین جشن تولد!", "EASY", "audio/starters_l_04.ogg", None, source="EXTRA_PRACTICE", audio_text_en="Happy birthday! Pipo is having a big chocolate cake at the party."),
                    ex("starters_l", 5, "LISTENING_QUIZ", "Part 4 — Listen: Which toy is under the bed?", "بخش ۴ — گوش بده: کدام اسباب‌بازی زیر تخت است؟", ["ball", "bike", "train"], "ball", "در جمله گفته شد: My blue ball is under the bed.", "یک اسباب‌بازی گرد برای بازی!", "MEDIUM", "audio/starters_l_05.ogg", None, source="EXTRA_PRACTICE", audio_text_en="Where is my blue ball? Oh, look! The blue ball is under the bed."),
                    ex("starters_l", 6, "LISTENING_QUIZ", "Part 4 — Listen to the playground action.", "بخش ۴ — به جمله زمین بازی گوش بده و فعل درست را انتخاب کن.", ["jumping", "singing", "kicking"], "jumping", "در جمله گفته شد: Look at Ben! He is jumping on the playground.", "با پا به بالا می‌پریم!", "MEDIUM", "audio/starters_l_06.ogg", None, source="EXTRA_PRACTICE", audio_text_en="Look at Ben on the playground! He is jumping very high."),
                ],
            },
            {
                "id": "starters_reading_writing",
                "titleEn": "Reading & Writing Practice (5 Parts)",
                "titleFa": "تمرین خواندن و نوشتن (۵ بخش)",
                "descriptionFa": "تشخیص درست/غلط، املای حروف درهم، تکمیل متن کوتاه و پاسخ به سؤال داستان",
                "maxShields": 5,
                "exercises": [
                    ex("starters_rw", 1, "TRUE_OR_FALSE", "Part 1 — Look at the book. Sentence: 'This is a book.'", "بخش ۱ — به تصویر کتاب نگاه کن. آیا جمله «This is a book.» درست است؟", ["True", "False"], "True", "بله! book به معنی کتاب است.", "تصویر کتاب را بررسی کن.", "EASY", "audio/starters_rw_01.ogg", "book", source="EXTRA_PRACTICE", audio_text_en="This is a book."),
                    ex("starters_rw", 2, "TRUE_OR_FALSE", "Part 2 — Picture check: 'The goat is sleeping.' (Look: it is eating!)", "بخش ۲ — اگر بز در حال خوردن باشد، آیا جمله «The goat is sleeping.» درست است؟", ["True", "False"], "False", "غلط است! sleeping یعنی خوابیدن، نه خوردن.", "تفاوت eating و sleeping را یادآوری کن.", "MEDIUM", "audio/starters_rw_02.ogg", "goat", source="EXTRA_PRACTICE", audio_text_en="The goat is sleeping."),
                    ex("starters_rw", 3, "WORD_ORDERING", "Part 3 — Unscramble the letters for 'سیب'.", "بخش ۳ — حروف را مرتب کن تا کلمه انگلیسی «سیب» ساخته شود.", ["p", "a", "e", "l", "p"], "apple", "آفرین! املای درست apple است.", "با حرف A شروع می‌شود.", "MEDIUM", None, "apple", source="EXTRA_PRACTICE", answer_audio_asset="audio/unit_07_v_apple.ogg", answer_audio_text_en="apple"),
                    ex("starters_rw", 4, "FILL_IN_BLANKS", "Part 4 — Complete the text: 'I smell a flower with my _____.'", "بخش ۴ — متن را کامل کن: من گل را با ... بو می‌کنم.", ["nose", "foot", "chair", "shoe"], "nose", "با بینی (nose) بو می‌کشیم!", "یکی از اعضای صورت است.", "EASY", None, "nose", source="EXTRA_PRACTICE", answer_audio_asset="audio/starters_rw_04_ans.ogg", answer_audio_text_en="I smell a flower with my nose."),
                    ex("starters_rw", 5, "SPELLING_PRACTICE", "Part 5 — Story question: Where is the ball? It is in the toy ___.", "بخش ۵ — حروف کلمه «جعبه» (box) را مرتب کن.", ["x", "b", "o"], "box", "آفرین! کلمه box سه حرف دارد.", "جعبه به انگلیسی: b-o-x", "MEDIUM", None, "toy_box", source="EXTRA_PRACTICE", answer_audio_asset="audio/starters_rw_05_ans.ogg", answer_audio_text_en="It is in the toy box."),
                    ex("starters_rw", 6, "SENTENCE_BUILDER", "Bonus Writing — Build a full sentence.", "تمرین نوشتن — این جمله را به ترتیب درست بچین.", ["wearing", "She", "dress.", "a", "is"], "She is wearing a dress.", "عالی! She is wearing a dress.", "با She شروع می‌شود.", "HARD", None, "dress", source="EXTRA_PRACTICE", answer_audio_asset="audio/starters_rw_06_ans.ogg", answer_audio_text_en="She is wearing a dress."),
                ],
            },
            {
                "id": "starters_vocabulary",
                "titleEn": "Starters Core Vocabulary",
                "titleFa": "مرور واژگان کلیدی استارترز",
                "descriptionFa": "مرور واژگان موضوعی مدرسه، خانواده، بدن، لباس، خانه، حیوانات، غذا و بازی",
                "maxShields": 5,
                "exercises": [
                    ex("starters_v", 1, "WORD_MATCHING", "Match classroom and family words.", "واژگان مدرسه و خانواده را به معنی فارسی وصل کن.", ["ruler", "mother", "crayon", "sister"], "ruler=خط‌کش|mother=مادر|crayon=مداد شمعی|sister=خواهر", "تمام جفت‌ها درست تطبیق داده شدند!", "دقت کن هر کلمه از کدام درس است.", "EASY", None, None, pairs=[
                        {"left": "ruler", "right": "خط‌کش", "imageKey": "ruler"},
                        {"left": "mother", "right": "مادر", "imageKey": "mother"},
                        {"left": "crayon", "right": "مداد شمعی", "imageKey": "crayon"},
                        {"left": "sister", "right": "خواهر", "imageKey": "sister"},
                    ], source="EXTRA_PRACTICE"),
                    ex("starters_v", 2, "ODD_ONE_OUT", "Find the word that is NOT food.", "کدام کلمه جزو خوراکی‌ها نیست؟", ["pizza", "salad", "jacket", "apple"], "jacket", "jacket (کاپشن) جزو لباس‌هاست نه خوراکی‌ها!", "سه کلمه دیگر خوراکی هستند.", "EASY", None, None, source="EXTRA_PRACTICE"),
                    ex("starters_v", 3, "PICTURE_MATCHING", "Pick the right word for the picture.", "کلمه انگلیسی درست تصویر را انتخاب کن.", ["kitchen", "bedroom", "bathroom", "couch"], "kitchen", "آفرین! این تصویر آشپزخانه (kitchen) است.", "جایی که غذا درست می‌کنیم.", "EASY", None, "kitchen", source="EXTRA_PRACTICE", answer_audio_asset="audio/unit_05_v_kitchen.ogg", answer_audio_text_en="kitchen"),
                    ex("starters_v", 4, "MULTIPLE_CHOICE", "Which word means 'دوچرخه'?", "کدام کلمه به معنی «دوچرخه» است؟", ["bike", "plane", "train", "doll"], "bike", "bike به معنی دوچرخه است.", "چرخ دارد و رکاب می‌زنیم!", "EASY", None, "bike", source="EXTRA_PRACTICE", answer_audio_asset="audio/unit_08_v_bike.ogg", answer_audio_text_en="bike"),
                ],
            },
        ],
        "speakingPrompts": [
            {
                "part": 1,
                "titleEn": "Part 1: Point & Identify",
                "titleFa": "بخش ۱: اشاره و معرفی در تصویر",
                "examinerPromptEn": "Hello! What's your name? Look at this picture. Where is the red backpack?",
                "examinerPromptFa": "سلام! اسمت چیست؟ به این تصویر نگاه کن. کوله‌پشتی قرمز کجاست؟",
                "modelAnswerEn": "Hello! My name is Sara. Here is the red backpack!",
                "modelAnswerFa": "سلام! اسم من سارا است. کوله‌پشتی قرمز اینجاست!",
            },
            {
                "part": 2,
                "titleEn": "Part 2: Object Cards",
                "titleFa": "بخش ۲: کارت‌های اشیا و مکان‌ها",
                "examinerPromptEn": "Look at the ball. Put the ball under the table. What is this?",
                "examinerPromptFa": "به توپ نگاه کن. توپ را زیر میز بگذار. این چیست؟",
                "modelAnswerEn": "It's a ball. Now the ball is under the table.",
                "modelAnswerFa": "این یک توپ است. حالا توپ زیر میز است.",
            },
            {
                "part": 3,
                "titleEn": "Part 3: Describe People & Animals",
                "titleFa": "بخش ۳: توصیف افراد و حیوانات",
                "examinerPromptEn": "What is the girl wearing? What is the duck doing?",
                "examinerPromptFa": "دختر چه لباسی پوشیده؟ اردک چه کار می‌کند؟",
                "modelAnswerEn": "She is wearing a blue dress. The duck is swimming.",
                "modelAnswerFa": "او یک پیراهن آبی پوشیده است. اردک دارد شنا می‌کند.",
            },
            {
                "part": 4,
                "titleEn": "Part 4: Talk About Yourself",
                "titleFa": "بخش ۴: گفت‌وگو درباره خودت",
                "examinerPromptEn": "How old are you? What is your favorite food? What games do you like?",
                "examinerPromptFa": "چند سالت است؟ غذای مورد علاقه‌ات چیست؟ چه بازی‌هایی دوست داری؟",
                "modelAnswerEn": "I am nine. My favorite food is pizza. I like riding my bike!",
                "modelAnswerFa": "من نه سالم است. غذای مورد علاقه‌ام پیتزا است. دوچرخه‌سواری دوست دارم!",
            },
        ],
    }


def build_cutouts():
    return {
        "id": "cutouts_catalog",
        "titleEn": "Cutouts & Printable A4 Activities",
        "titleFa": "کارت‌های بریدنی و برگه‌های چاپی (A4)",
        "descriptionFa": "تمام برگه‌های زیر با طراحی اختصاصی زبانینو (Zabanino) و در اندازه استاندارد A4 ساخته شده‌اند. می‌توانید آن‌ها را چاپ کنید، برش بزنید و بدون نیاز به صفحه نمایش تمرین کنید!",
        "items": [
            {
                "id": "cutout_01",
                "titleEn": "Unit 1 — Classroom Flashcards",
                "titleFa": "فلش‌کارت‌های وسایل کلاس (واحد ۱)",
                "category": "Flashcards",
                "unitRef": "unit_01",
                "pdfAsset": "printables/cutout_01_classroom_flashcards.pdf",
                "descriptionFa": "کارت‌های قابل برش وسایل مدرسه با کلمه انگلیسی، تلفظ فارسی و جای رنگ‌آمیزی.",
                "cards": ["backpack", "book", "chair", "crayon", "desk", "eraser", "marker", "pen", "pencil", "ruler"],
            },
            {
                "id": "cutout_02",
                "titleEn": "Units 2–3 — Family & Body Matching Sheet",
                "titleFa": "برگه تطبیق خانواده و اعضای بدن (واحدهای ۲ و ۳)",
                "category": "Matching Sheet",
                "unitRef": "unit_02",
                "pdfAsset": "printables/cutout_02_family_body_matching.pdf",
                "descriptionFa": "برگه وصل‌کردنی و کارت‌های بریدنی اعضای خانواده و اعضای بدن با فعالیت حواس.",
                "cards": ["mother", "father", "brother", "sister", "head", "eye", "ear", "nose", "hand", "foot"],
            },
            {
                "id": "cutout_03",
                "titleEn": "Unit 4 — Clothes & Colors Word Cards",
                "titleFa": "کارت‌های لباس و رنگ‌ها (واحد ۴)",
                "category": "Word Cards",
                "unitRef": "unit_04",
                "pdfAsset": "printables/cutout_03_clothes_dressup_cards.pdf",
                "descriptionFa": "کارت‌های لباس برای بازی «امروز چه پوشیده‌ای؟» و تمرین آب‌وهوا.",
                "cards": ["hat", "shirt", "jacket", "pants", "dress", "shoes", "boots", "gloves"],
            },
            {
                "id": "cutout_04",
                "titleEn": "Units 5–6 — Home & Farm Worksheets",
                "titleFa": "کاربرگ خانه و حیوانات مزرعه (واحدهای ۵ و ۶)",
                "category": "Worksheet",
                "unitRef": "unit_05",
                "pdfAsset": "printables/cutout_04_home_farm_worksheets.pdf",
                "descriptionFa": "کاربرگ تمرین اتاق‌های خانه، شکل‌های هندسی و حیوانات مزرعه.",
                "cards": ["kitchen", "bedroom", "living room", "cow", "duck", "frog", "goat", "horse"],
            },
            {
                "id": "cutout_05",
                "titleEn": "Units 7–8 — Party Food & Toys Cards",
                "titleFa": "کارت‌های جشن تولد و اسباب‌بازی‌ها (واحدهای ۷ و ۸)",
                "category": "Picture Cards",
                "unitRef": "unit_07",
                "pdfAsset": "printables/cutout_05_party_toys_wordcards.pdf",
                "descriptionFa": "کارت‌های غذاهای جشن، روزهای هفته و اسباب‌بازی‌ها برای بازی حافظه روی میز.",
                "cards": ["cake", "pizza", "apple", "salad", "ball", "bike", "doll", "train"],
            },
            {
                "id": "cutout_06",
                "titleEn": "Unit 9 — Zabanino Adventure Board Game",
                "titleFa": "بازی رومیزی ماجراجویی زبانینو (کل دوره)",
                "category": "Board Game",
                "unitRef": "unit_09",
                "pdfAsset": "printables/cutout_06_playtime_boardgame.pdf",
                "descriptionFa": "صفحه بازی رومیزی A4 قابل چاپ با ۲۴ خانه آموزشی از شروع تا قهرمانی!",
                "cards": ["catching", "dancing", "jumping", "kicking", "riding", "running", "singing", "throwing"],
            },
            {
                "id": "cutout_07",
                "titleEn": "Pre A1 Starters Practice Sheet",
                "titleFa": "برگه تمرین آزمون کمبریج استارترز",
                "category": "Practice Sheet",
                "unitRef": "starters",
                "pdfAsset": "printables/cutout_07_starters_practice_sheet.pdf",
                "descriptionFa": "برگه تمرین نوشتاری، املا و جدول خودارزیابی سپرهای افتخار Pre A1 Starters.",
                "cards": ["listening", "reading", "writing", "speaking"],
            },
        ],
    }


def enrich_audio_assets(units, starters):
    """Attaches bundled .ogg audio paths to EVERY story, phonics word/drill, value phrase, and Starters speaking prompt/answer."""
    for u in units:
        uid = u["id"]
        # Full story + individual story panels
        panels = u["story"].get("panels", [])
        if panels:
            u["story"]["audioAsset"] = f"audio/{uid}_story_full.ogg"
        for p_idx, panel in enumerate(panels):
            panel["audioAsset"] = f"audio/{uid}_st_{p_idx+1}.ogg"
        # Phonics full drill + every individual phonics blend word
        u["phonics"]["audioAsset"] = f"audio/{uid}_ph.ogg"
        for b_idx, bw in enumerate(u["phonics"].get("blendWords", [])):
            bw["audioAsset"] = f"audio/{uid}_ph_{b_idx+1}.ogg"
        # Value practice phrase audio
        u["values"]["audioAsset"] = f"audio/{uid}_val.ogg"

    for sp in starters.get("speakingPrompts", []):
        part = sp["part"]
        sp["audioAsset"] = f"audio/starters_sp_{part}_q.ogg"
        sp["modelAnswerAudioAsset"] = f"audio/starters_sp_{part}_a.ogg"


def validate_all(units, checkpoints, starters, cutouts):
    seen_ids = set()
    errors = []

    def check_unique(item_id, ctx):
        if not item_id or not item_id.strip():
            errors.append(f"Empty ID in {ctx}")
        elif item_id in seen_ids:
            errors.append(f"Duplicate ID '{item_id}' in {ctx}")
        else:
            seen_ids.add(item_id)

    def check_exercise_rules(e):
        if e["type"] not in VALID_EXERCISE_TYPES:
            errors.append(f"Invalid exercise type {e['type']} in {e['id']}")
        if not e["correctAnswer"]:
            errors.append(f"Missing correctAnswer in {e['id']}")
        if not e["promptEn"] or not e["promptFa"] or not e["explanationFa"]:
            errors.append(f"Missing prompt/explanation in {e['id']}")
        if e["type"] == "DICTATION" and e.get("options"):
            errors.append(f"DICTATION '{e['id']}' must have empty options (not multiple choice)")
        if e["type"] in ("SPELLING_PRACTICE", "WORD_ORDERING") and len(e.get("options", [])) < 3:
            errors.append(f"{e['type']} '{e['id']}' must have >=3 scrambled letter tiles")
        if e.get("audioAsset") and not e.get("audioTextEn"):
            errors.append(f"Exercise '{e['id']}' has audioAsset without explicit audioTextEn")
        if e["type"] in ("PICTURE_MATCHING", "PICTURE_DESCRIPTION", "QUICK_QUIZ") and e.get("audioAsset"):
            errors.append(f"Exercise '{e['id']}' ({e['type']}) must not spoil answer with pre-answer audioAsset")

    for u in units:
        check_unique(u["id"], "unit")
        assert u["titleEn"] and u["titleFa"], f"Missing unit title {u['id']}"
        vocab_ids = set()
        for v in u["vocabulary"]:
            check_unique(v["id"], f"{u['id']}.vocab")
            vocab_ids.add(v["id"])
            if not v["wordEn"] or not v["meaningFa"]:
                errors.append(f"Empty word/meaning in {v['id']}")
            hint = v.get("pronunciationHintFa", "")
            if not hint.strip():
                errors.append(f"Missing Persian pronunciation hint in {v['id']}")
            else:
                for token in hint.replace("\u200c", " ").split():
                    has_persian_letters = any("\u0600" <= char <= "\u06ff" for char in token)
                    has_vowel_mark = any("\u064b" <= char <= "\u065f" for char in token)
                    # "eye" is transcribed with the conventional long-vowel spelling «آی»;
                    # adding a short-vowel mark would suggest a different sound to Persian readers.
                    if has_persian_letters and not has_vowel_mark and token != "آی":
                        errors.append(f"Pronunciation hint needs vowel marks in {v['id']}: {token}")
            if v["unitId"] != u["id"]:
                errors.append(f"Unit mismatch in {v['id']}")
            if not v.get("exampleAudioAsset"):
                errors.append(f"Missing exampleAudioAsset in {v['id']}")
        ex_ids = set()
        for e in u["exercises"]:
            check_unique(e["id"], f"{u['id']}.exercise")
            ex_ids.add(e["id"])
            check_exercise_rules(e)
        for l in u["lessons"]:
            check_unique(l["id"], f"{u['id']}.lesson")
            for vid in l["vocabularyIds"]:
                if vid not in vocab_ids:
                    errors.append(f"Broken vocab ref {vid} in {l['id']}")
            for eid in l["exerciseIds"]:
                if eid not in ex_ids:
                    errors.append(f"Broken exercise ref {eid} in {l['id']}")

    for cp in checkpoints:
        check_unique(cp["id"], "checkpoint")
        for e in cp["exercises"]:
            check_unique(e["id"], f"{cp['id']}.exercise")
            check_exercise_rules(e)

    for p in starters["papers"]:
        check_unique(p["id"], "starters.paper")
        for e in p["exercises"]:
            check_unique(e["id"], f"{p['id']}.exercise")
            check_exercise_rules(e)

    for c in cutouts["items"]:
        check_unique(c["id"], "cutouts")

    if errors:
        print("VALIDATION FAILED:")
        for err in errors:
            print("  -", err)
        sys.exit(1)

    total_vocab = sum(len(u["vocabulary"]) for u in units)
    total_ex = (
        sum(len(u["exercises"]) for u in units)
        + sum(len(cp["exercises"]) for cp in checkpoints)
        + sum(len(p["exercises"]) for p in starters["papers"])
    )
    print(f"VALIDATION PASSED! {len(units)} units, {len(checkpoints)} checkpoints, {total_vocab} vocab items, {total_ex} exercises, {len(seen_ids)} unique IDs.")


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)


def validate_pack_manifest(manifest_relative: str):
    """Validate supplemental app-authored bundles without treating them as publisher content."""

    def check_english_fields(value, context="unit"):
        if isinstance(value, dict):
            for key, child in value.items():
                if isinstance(child, str) and (key.endswith("En") or key == "promptEnOnly"):
                    if any("\u0600" <= char <= "\u06ff" for char in child):
                        raise SystemExit(f"Persian text leaked into English field {context}.{key}")
                check_english_fields(child, f"{context}.{key}")
        elif isinstance(value, list):
            for index, child in enumerate(value):
                check_english_fields(child, f"{context}[{index}]")
    manifest_path = ASSETS_DIR / manifest_relative
    mirror_path = CONTENT_MIRROR_DIR / manifest_relative
    if not manifest_path.is_file() or not mirror_path.is_file():
        raise SystemExit(f"Missing companion pack manifest or mirror: {manifest_relative}")
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if manifest != json.loads(mirror_path.read_text(encoding="utf-8")):
        raise SystemExit(f"Companion pack manifest differs from mirror: {manifest_relative}")
    if len(manifest.get("unitFiles", [])) != 9:
        raise SystemExit(f"Companion pack must contain nine ordered units: {manifest_relative}")
    ids = set()
    for relative in manifest["unitFiles"]:
        unit_path = ASSETS_DIR / relative
        mirror_unit_path = CONTENT_MIRROR_DIR / relative
        if not unit_path.is_file() or not mirror_unit_path.is_file():
            raise SystemExit(f"Missing companion unit or mirror: {relative}")
        raw = unit_path.read_text(encoding="utf-8")
        unit = json.loads(raw)
        check_english_fields(unit, relative)
        if raw != mirror_unit_path.read_text(encoding="utf-8"):
            raise SystemExit(f"Companion unit differs from mirror: {relative}")
        vocab_ids = {item["id"] for item in unit.get("vocabulary", [])}
        exercise_ids = {item["id"] for item in unit.get("exercises", [])}
        records = [unit["id"]] + list(vocab_ids) + list(exercise_ids) + [item["id"] for item in unit.get("lessons", [])]
        if len(records) != len(set(records)) or ids.intersection(records):
            raise SystemExit(f"Duplicate ID in companion pack unit: {relative}")
        ids.update(records)
        if any(item.get("sourceTag") != "EXTRA_PRACTICE" for item in unit.get("vocabulary", []) + unit.get("exercises", [])):
            raise SystemExit(f"Supplemental exercise is missing EXTRA_PRACTICE source tag: {relative}")
        if len(unit.get("lessons", [])) != 3 or len(unit.get("exercises", [])) < 6:
            raise SystemExit(f"Companion unit lacks the expected three lessons or six practice activities: {relative}")
        alignment = unit.get("bookAlignment", {})
        if not alignment.get("alignedSections") or not alignment.get("noteEn") or not alignment.get("noteFa"):
            raise SystemExit(f"Companion unit is missing its book-section alignment note: {relative}")
        if not unit.get("clil", {}).get("projectPromptEn") or not unit.get("clil", {}).get("projectPromptFa"):
            raise SystemExit(f"Companion unit is missing its original cross-curricular mini-project: {relative}")
        for component in ("studentBook", "workbook"):
            status = alignment.get(f"{component}PageStatus")
            pages = alignment.get(f"{component}Pages", "")
            if status not in {"VERIFIED", "PENDING_VERIFICATION"} or (status == "VERIFIED" and not pages):
                raise SystemExit(f"Invalid {component} page mapping status in {relative}")
        for lesson in unit.get("lessons", []):
            if not lesson.get("selfCheckEn") or not lesson.get("selfCheckFa"):
                raise SystemExit(f"Lesson lacks a bilingual self-assessment prompt: {lesson['id']}")
            if not set(lesson.get("vocabularyIds", [])).issubset(vocab_ids):
                raise SystemExit(f"Unknown vocabulary reference in {lesson['id']}")
            if not set(lesson.get("exerciseIds", [])).issubset(exercise_ids):
                raise SystemExit(f"Unknown exercise reference in {lesson['id']}")
    print(f"Companion pack validated: {manifest_relative}, {len(manifest['unitFiles'])} units, {len(ids)} unique IDs.")


def validate_series_catalog_index():
    """Check the learning-series index without inventing or promoting page mappings."""
    asset_path = ASSETS_DIR / "series_catalog.json"
    mirror_path = CONTENT_MIRROR_DIR / "series_catalog.json"
    if not asset_path.exists() or not mirror_path.exists():
        raise SystemExit("Missing series_catalog.json in app assets or content/ mirror.")

    catalog = json.loads(asset_path.read_text(encoding="utf-8"))
    mirror = json.loads(mirror_path.read_text(encoding="utf-8"))
    if catalog != mirror:
        raise SystemExit("series_catalog.json differs between app assets and content/ mirror.")
    if catalog.get("schemaVersion") != 1:
        raise SystemExit("Unsupported series catalog schemaVersion.")

    series = catalog.get("series", [])
    by_id = {item.get("seriesId"): item for item in series}
    if len(by_id) != len(series) or not {"bigenglish", "newbigfun"}.issubset(by_id):
        raise SystemExit("Catalog must contain unique Big English and New Big Fun series entries.")
    big_english_levels = by_id["bigenglish"].get("levels", [])
    if [level.get("levelNumber") for level in big_english_levels] != list(range(1, 7)):
        raise SystemExit("Big English catalog must list levels 1 through 6 in order.")
    big_fun_levels = by_id["newbigfun"].get("levels", [])
    if [level.get("levelNumber") for level in big_fun_levels] != [1, 2, 3]:
        raise SystemExit("New Big Fun catalog must list levels 1 through 3 in order.")
    levels = big_english_levels + big_fun_levels
    ids = [level.get("levelId") for level in levels]
    if len(set(ids)) != len(ids) or any(not value for value in ids):
        raise SystemExit("Catalog level IDs must be present and unique.")

    current_packs = 0
    warnings = []
    for level in levels:
        is_current = level.get("packStatus") == "CURRENT_APP_PACK"
        if is_current:
            current_packs += 1
            manifest = level.get("currentContentManifest")
            if not manifest or not (ASSETS_DIR / manifest).is_file():
                raise SystemExit(f"Current content manifest missing for {level['levelId']}.")
            if manifest.startswith("series/"):
                validate_pack_manifest(manifest)
        elif level.get("currentContentManifest") is not None:
            raise SystemExit(f"Unimplemented level {level['levelId']} points to another pack.")
        if level.get("sourceVerificationStatus") != "PENDING_VERIFICATION":
            raise SystemExit(f"Unverified publisher metadata was promoted for {level['levelId']}.")
        for field, raw_isbn in [("studentBookIsbn", level.get("studentBookIsbn")),
                                ("workbookIsbn", level.get("workbookIsbn"))]:
            if not isbn13_checksum_valid(raw_isbn or ""):
                warnings.append(f"{level['levelId']}.{field} needs ISBN/source verification: {raw_isbn}")
        for component in level.get("components", []):
            if not isbn13_checksum_valid(component.get("isbn", "")):
                warnings.append(
                    f"{level['levelId']}.{component.get('componentId')} needs ISBN/source verification: "
                    f"{component.get('isbn', '')}"
                )

    if current_packs < 1 or levels[0].get("packStatus") != "CURRENT_APP_PACK":
        raise SystemExit("The existing Level 1 pack must remain available.")
    for level in levels:
        if level.get("packStatus") not in {"CURRENT_APP_PACK", "NOT_IMPLEMENTED"}:
            raise SystemExit(f"Unknown pack status for {level['levelId']}.")

    print(
        f"Series catalog validated: {len(series)} series, {len(levels)} ordered levels, {current_packs} available content packs, "
        f"{len(levels) - current_packs} pending content packs; source/page/rights audits remain pending."
    )
    for warning in warnings:
        print(f"WARNING: {warning}")


def isbn13_checksum_valid(value: str) -> bool:
    digits = value.strip()
    if len(digits) != 13 or not digits.isdigit():
        return False
    checksum = sum(int(digit) * (1 if index % 2 == 0 else 3) for index, digit in enumerate(digits[:12]))
    return (10 - checksum % 10) % 10 == int(digits[-1])


def main():
    units = build_units()
    for unit in units:
        unit["bookAlignment"] = get_book_alignment("be1", unit.get("unitNumber", 0))
        unit["bookPagesRef"] = unit["bookAlignment"]["studentBookPages"]
        for lesson in unit.get("lessons", []):
            lesson.update(get_lesson_self_check(lesson.get("order", 6)))
        clil = unit.get("clil", {})
        clil.setdefault(
            "projectPromptEn",
            f"Create a small poster about the unit topic ‘{unit['titleEn']}’. Draw one example, label it with three unit words, and present it to a partner.",
        )
        clil.setdefault(
            "projectPromptFa",
            f"روی کاغذ یک پوستر کوچک دربارهٔ «{unit['titleFa']}» بساز. یک نمونه بکش، سه واژهٔ این واحد را اضافه کن و آن را برای هم‌کلاسی‌ات توضیح بده.",
        )
    units_by_id = {u["id"]: u for u in units}
    checkpoints = build_checkpoints(units_by_id)
    starters = build_starters()
    cutouts = build_cutouts()

    enrich_audio_assets(units, starters)
    validate_all(units, checkpoints, starters, cutouts)

    # Write manifest & individual files into app assets + content/ mirror
    manifest = {
        "schemaVersion": 3,
        "appBrand": "Zabanino",
        "appBrandFa": "زبانینو",
        "sloganFa": "زبان یاد بگیر، دنیای تازه کشف کن!",
        "sloganEn": "Learn a Language, Discover a New World!",
        "referenceBook": "Big English 1 — Student Book — Second Edition (ISBN 9781292202907)",
        "unitFiles": [f"{u['id']}.json" for u in units],
        "checkpointFiles": [f"{cp['id']}.json" for cp in checkpoints],
        "startersFile": "starters.json",
        "cutoutsFile": "cutouts.json",
    }
    write_json(ASSETS_DIR / "manifest.json", manifest)
    write_json(CONTENT_MIRROR_DIR / "manifest.json", manifest)

    for u in units:
        write_json(ASSETS_DIR / f"{u['id']}.json", u)
        folder_name = u["id"].replace("_", "-")
        write_json(CONTENT_MIRROR_DIR / folder_name / f"{u['id']}.json", u)

    for cp in checkpoints:
        write_json(ASSETS_DIR / f"{cp['id']}.json", cp)
        folder_name = cp["id"].replace("_", "-")
        write_json(CONTENT_MIRROR_DIR / folder_name / f"{cp['id']}.json", cp)

    write_json(ASSETS_DIR / "starters.json", starters)
    write_json(CONTENT_MIRROR_DIR / "starters" / "starters.json", starters)

    write_json(ASSETS_DIR / "cutouts.json", cutouts)
    write_json(CONTENT_MIRROR_DIR / "cutouts" / "cutouts.json", cutouts)

    # Apply v3 bilingual enrichment (full English immersion fields + Zabanino/Zino branding + zero-Persian validation)
    import enrich_bilingual_v3
    enrich_bilingual_v3.main()
    validate_series_catalog_index()


if __name__ == "__main__":
    main()
