#!/usr/bin/env python3
"""Generate an original, offline Big English 2 companion pack from verified topic aims.

No publisher wording, activities, answers, art, audio, or page layouts are reproduced.
The source book informs topic sequencing only; all lesson text and practice below are new.
"""
import json
from pathlib import Path
from book_alignment import get_book_alignment, get_lesson_self_check
from companion_vocabulary_examples import EXAMPLES
from companion_pronunciation_hints import PRONUNCIATION_HINTS

ROOT = Path(__file__).resolve().parent.parent
ASSET = ROOT / "app/src/main/assets/content/series/bigenglish-2"
MIRROR = ROOT / "content/series/bigenglish-2"

# Each item is an original learning prompt on a topic visible in the Student Book 2 contents.
UNITS = [
    ("In My Classroom", "در کلاس من", "وسایل کلاس و کارهای هنری", "What are the children doing?", "They are making a poster.", [
        ("notebook", "دفتر", "This is my new notebook."), ("pencil case", "جامدادی", "My pencils are in the pencil case."),
        ("scissors", "قیچی", "Please use the scissors carefully."), ("shelf", "قفسه", "The storybooks are on the shelf."),
        ("poster", "پوستر", "Our class made a colorful poster.")]),
    ("My Games", "بازی‌های من", "بازی‌ها، ورزش‌ها و جایگاه‌ها", "Where is the ball?", "It is between the cones.", [
        ("basketball", "بسکتبال", "We play basketball after school."), ("skateboard", "اسکیت‌بورد", "My skateboard is blue."),
        ("slide", "سرسره", "The children are near the slide."), ("between", "بین", "The ball is between two bags."),
        ("behind", "پشت", "The kite is behind the tree.")]),
    ("In My House", "در خانهٔ من", "اتاق‌ها و وسایل خانه", "Where is the lamp?", "It is beside the bed.", [
        ("bathtub", "وان", "The bathtub is in the bathroom."), ("closet", "کمد", "My jacket is in the closet."),
        ("dresser", "دراور", "The socks are in the dresser."), ("fridge", "یخچال", "The milk is in the fridge."),
        ("cousin", "پسرعمو یا دخترعمو", "My cousin visits on Friday.")]),
    ("In My Town", "در شهر من", "مکان‌های شهری و مسیرپرسیدن", "Is there a bookstore nearby?", "Yes, there is, across the street.", [
        ("bank", "بانک", "The bank is next to the café."), ("bookstore", "کتاب‌فروشی", "The bookstore has many storybooks."),
        ("bus stop", "ایستگاه اتوبوس", "We wait at the bus stop."), ("post office", "ادارهٔ پست", "She sends a card at the post office."),
        ("supermarket", "سوپرمارکت", "Dad buys fruit at the supermarket.")]),
    ("My Dream Job", "شغل رؤیایی من", "شغل‌ها و بیان علاقه", "What would you like to be?", "I would like to be a vet.", [
        ("artist", "هنرمند", "The artist paints a mountain."), ("athlete", "ورزشکار", "The athlete trains every day."),
        ("chef", "سرآشپز", "The chef makes a healthy lunch."), ("pilot", "خلبان", "A pilot flies an airplane."),
        ("writer", "نویسنده", "The writer creates a new story.")]),
    ("My Day", "روز من", "ساعت و کارهای روزانه", "When does your class start?", "It starts at eight o'clock.", [
        ("get up", "از خواب بیدارشدن", "I get up early on school days."), ("finish", "تمام‌کردن", "We finish our lesson at noon."),
        ("go to bed", "به رختخواب رفتن", "I go to bed before nine."), ("start", "شروع‌شدن", "The show starts at six."),
        ("watch TV", "تلویزیون تماشا کردن", "We watch TV together on Saturday.")]),
    ("My Favorite Food", "غذای مورد علاقهٔ من", "خوراکی‌ها و سلیقه", "Do you like strawberries?", "Yes, I do. I like sweet fruit.", [
        ("carrot", "هویج", "A carrot is a crunchy vegetable."), ("lemonade", "لیموناد", "We drink lemonade on a warm day."),
        ("mango", "انبه", "This mango is ripe."), ("spaghetti", "اسپاگتی", "We have spaghetti for dinner."),
        ("yogurt", "ماست", "I eat yogurt with fruit.")]),
    ("Wild Animals", "جانوران وحشی", "جانوران و توانایی‌ها", "Can a kangaroo jump?", "Yes, it can jump far.", [
        ("cheetah", "یوزپلنگ", "A cheetah can run quickly."), ("crocodile", "تمساح", "A crocodile lives near water."),
        ("giraffe", "زرافه", "A giraffe has a long neck."), ("parrot", "طوطی", "A parrot has colorful feathers."),
        ("zebra", "گورخر", "Every zebra has a striped coat.")]),
    ("Fun All Year", "سرگرمی در تمام سال", "ماه‌ها و عادت‌های تکراری", "What do you usually do in July?", "I often visit my grandparents.", [
        ("January", "ژانویه", "January begins a new calendar year."), ("April", "آوریل", "The weather is mild in April."),
        ("July", "ژوئیه", "Our summer break starts in July."), ("October", "اکتبر", "Leaves change color in October."),
        ("December", "دسامبر", "December is the last month of the year.")]),
]

LESSON_TITLES = [("Notice and Explore", "دقت کن و کشف کن"), ("Model and Practise", "الگو را ببین و تمرین کن"),
                 ("Use It and Reflect", "به‌کار ببر و بازاندیشی کن")]

def build_unit(number, row, pack_id="be2"):
    title, title_fa, subtitle, question, answer, words = row
    uid = f"{pack_id}_unit_{number:02d}"
    book_alignment = get_book_alignment(pack_id, number)
    normalized_words = []
    for item in words:
        if len(item) == 4:
            word, meaning, example, example_fa = item
        elif len(item) == 3 and pack_id == "be2":
            word, meaning, example = item
            try:
                example_fa = EXAMPLES["be2"][number - 1][word]
            except (KeyError, IndexError) as exc:
                raise ValueError(f"Missing Persian example translation for Big English 2 unit {number}: {word}") from exc
        else:
            raise ValueError(f"Every {pack_id} vocabulary entry needs an original English example and Persian translation")
        if not example.strip() or not example_fa.strip():
            raise ValueError(f"Empty vocabulary example for {pack_id} unit {number}: {word}")
        pronunciation_hint = PRONUNCIATION_HINTS.get(word.strip().casefold(), "")
        if not pronunciation_hint:
            raise ValueError(f"Missing Persian pronunciation hint for {pack_id} unit {number}: {word}")
        normalized_words.append((word, meaning, example, example_fa, pronunciation_hint))
    vocab = []
    for i, (word, meaning, example, example_fa, pronunciation_hint) in enumerate(normalized_words, 1):
        vocab.append({"id": f"{uid}_v{i:02d}", "unitId": uid, "wordEn": word, "meaningFa": meaning,
                      "pronunciationHintFa": pronunciation_hint, "audioAsset": f"audio/{uid}_v{i:02d}_word.ogg",
                      "exampleAudioAsset": f"audio/{uid}_v{i:02d}_example.ogg",
                      "imageKey": word.lower().replace(" ", "_"),
                      "exampleEn": example, "exampleFa": example_fa, "category": f"unit_{number}",
                      "sourceTag": "EXTRA_PRACTICE"})
    exercises = []
    for i, (word, meaning, example, example_fa, pronunciation_hint) in enumerate(normalized_words, 1):
        options = [meaning] + [w[1] for j, w in enumerate(words, 1) if j != i][:3]
        exercises.append({"id": f"{uid}_ex{i:02d}", "unitId": uid, "type": "MULTIPLE_CHOICE",
                          "promptEn": f"Choose the Persian meaning of {word}.", "promptEnOnly": f"Choose the meaning of {word}.",
                          "promptFa": f"معنی فارسی واژهٔ {word} کدام است؟", "options": options,
                          "optionsEn": [word] + [w[0] for j, w in enumerate(words, 1) if j != i][:3],
                          "correctAnswer": meaning, "correctAnswerEn": word,
                          "audioAsset": f"audio/{uid}_v{i:02d}_word.ogg", "audioTextEn": word,
                          "answerAudioAsset": f"audio/{uid}_v{i:02d}_example.ogg", "answerAudioTextEn": example,
                          "explanationEn": f"{word}: {example}", "explanationFa": f"{word} یعنی «{meaning}». مثال: {example}",
                          "hintFa": "به جملهٔ نمونه توجه کن.", "difficulty": "EASY" if number < 5 else "MEDIUM",
                          "imageKey": word.lower().replace(" ", "_"), "sourceTag": "EXTRA_PRACTICE",
                          "targetVocabId": f"{uid}_v{i:02d}"})
    grammar = {"id": f"{uid}_grammar", "unitId": uid, "titleEn": "Useful sentence pattern", "titleFa": "الگوی کاربردی جمله",
               "explanationEn": "Notice the question and answer, then make a true sentence of your own.",
               "explanationFa": "به پرسش و پاسخ توجه کن و یک جملهٔ واقعی از خودت بساز.", "pattern": f"{question} — {answer}",
               "examples": [
                   {"en": question, "fa": "پرسش را با صدای بلند بخوان.", "audioAsset": f"audio/{uid}_grammar_question.ogg"},
                   {"en": answer, "fa": "پاسخ را با اطلاعات خودت تغییر بده.", "audioAsset": f"audio/{uid}_grammar_answer.ogg"},
               ],
               "sourceTag": "EXTRA_PRACTICE"}
    answer_tiles = answer.split()
    # Short controlled practice plus a sentence-construction task give the grammar stage
    # two different interactions; all answer choices remain authored for this unit.
    answer_token = answer.split()[-1].rstrip(".,?!;:")
    distractors = [word for word, *_ in normalized_words if word.casefold() != answer_token.casefold()]
    blank_options = [answer_token] + distractors[:3]
    blank_prompt = answer.replace(answer_token, "_____", 1)
    exercises.append({"id": f"{uid}_ex_blank", "unitId": uid, "type": "FILL_IN_BLANKS",
                      "promptEn": f"Complete the model answer: {blank_prompt}",
                      "promptEnOnly": f"Complete the model answer: {blank_prompt}",
                      "promptFa": f"پاسخ را کامل کن: {blank_prompt}", "options": blank_options,
                      "optionsEn": blank_options, "correctAnswer": answer_token, "correctAnswerEn": answer_token,
                          "explanationEn": f"The complete answer is: {answer}",
                          "explanationFa": f"پاسخ کامل این است: {answer}",
                      "answerAudioAsset": f"audio/{uid}_grammar_answer.ogg", "answerAudioTextEn": answer,
                      "difficulty": "EASY" if number < 5 else "MEDIUM", "sourceTag": "EXTRA_PRACTICE"})
    grammar_exercise = {"id": f"{uid}_ex_grammar", "unitId": uid, "type": "SENTENCE_BUILDER",
                        "promptEn": "Build the model answer with the word tiles.",
                        "promptEnOnly": "Build the model answer with the word tiles.",
                        "promptFa": "با واژه‌ها جملهٔ پاسخ را بساز.", "options": answer_tiles,
                        "optionsEn": answer_tiles, "correctAnswer": answer, "correctAnswerEn": answer,
                        "explanationEn": f"Read the sentence aloud: {answer}",
                        "explanationFa": "به ترتیب واژه‌ها دقت کن و جمله را یک بار با صدای بلند بخوان.",
                        "answerAudioAsset": f"audio/{uid}_grammar_answer.ogg", "answerAudioTextEn": answer,
                        "difficulty": "EASY" if number < 5 else "MEDIUM", "sourceTag": "EXTRA_PRACTICE"}
    exercises.append(grammar_exercise)
    lessons = []
    vocab_exercise_ids = [f"{uid}_ex{j:02d}" for j in range(1, len(words) + 1)]
    lesson_exercise_ids = [vocab_exercise_ids, [f"{uid}_ex_blank", f"{uid}_ex_grammar"],
                           vocab_exercise_ids + [f"{uid}_ex_blank", f"{uid}_ex_grammar"]]
    for i, (en, fa) in enumerate(LESSON_TITLES, 1):
        exids = lesson_exercise_ids[i - 1]
        lessons.append({"id": f"{uid}_lesson{i}", "unitId": uid, "order": i,
                        "kind": ["VOCABULARY", "GRAMMAR", "REVIEW_TEST"][i-1], "titleEn": en, "titleFa": fa,
                        "instructionEn": ["Look at the picture cues, predict the topic, and notice which words are familiar.",
                                           "Listen to the model question and answer. Try changing one detail to make it true for you.",
                                           "Take turns using the words and sentence pattern in a new situation, then reflect on what you can do."][i-1],
                        "instructionFa": ["به نشانه‌های تصویری نگاه کن، موضوع را حدس بزن و واژه‌های آشنا را پیدا کن.",
                                          "به پرسش و پاسخ الگو گوش بده و یک بخش را برای خودت تغییر بده.",
                                          "با هم‌کلاسی‌ات نوبتی واژه‌ها و الگوی جمله را در موقعیتی تازه به‌کار ببر و بعد به یادگیری‌ات فکر کن."][i-1],
                        "objectives": [
                            f"I can recognize and say the key words about {title.lower()}.",
                            f"I can use the model question and answer about {title.lower()}.",
                            f"I can use one new word in a sentence and say what I learned about {title.lower()}."
                        ][i-1:i], "vocabularyIds": [v["id"] for v in vocab],
                        "exerciseIds": exids, "sourceTag": "EXTRA_PRACTICE", **get_lesson_self_check(i)})
    return {"id": uid, "order": number, "unitNumber": number, "code": f"{pack_id.upper()}-U{number}", "titleEn": title,
            "titleFa": title_fa, "subtitleEn": f"Original practice for {title.lower()}", "subtitleFa": subtitle, "themeColorHex": "#0F766E",
            "accentColorHex": "#2DD4BF", "bookPagesRef": book_alignment["studentBookPages"],
            "objectives": [{"en": f"Use English to talk about {title.lower()}.", "fa": subtitle}, {"en": "Use a new English question and answer with confidence.",
                           "fa": "یک پرسش و پاسخ انگلیسی تازه را با اطمینان به کار ببر."}],
            "vocabulary": vocab, "grammarPatterns": [grammar],
            "dialogues": [{"id": f"{uid}_dialogue", "unitId": uid, "titleEn": "A short original conversation",
                           "titleFa": "گفت‌وگوی کوتاه و تألیفی", "lines": [
                               {"speaker": "A", "textEn": question, "textFa": "پرسش را بخوان.", "audioAsset": f"audio/{uid}_dialogue_l1.ogg"},
                               {"speaker": "B", "textEn": answer, "textFa": "پاسخ را بخوان و با اطلاعات خودت جایگزین کن.", "audioAsset": f"audio/{uid}_dialogue_l2.ogg"}],
                           "sourceTag": "EXTRA_PRACTICE"}],
            "phonics": {"sounds": "Review and say", "titleEn": "Read aloud", "titleFa": "بلندخوانی",
                        "explanationEn": "Say each word clearly, then read its example sentence.",
                        "explanationFa": "هر واژه را واضح بگو و سپس جملهٔ نمونه‌اش را بخوان.",
                        "audioAsset": f"audio/{uid}_phonics_all.ogg",
                        "audioTextEn": ". ".join(w[0] for w in words[:3]),
                        "blendWords": [{"parts": w[0], "word": w[0], "fa": w[1],
                                       "audioAsset": f"audio/{uid}_phonics_{i:02d}.ogg"}
                                      for i, w in enumerate(words[:3], 1)]},
            "clil": {"area": "Everyday knowledge", "titleEn": "Connect English to life", "titleFa": "پیوند انگلیسی با زندگی",
                     "summaryEn": f"Use English to talk about {title.lower()} and describe one example.", "summaryFa": subtitle,
                     "keyWords": [{"en": w[0], "fa": w[1]} for w in words[:3]],
                     "projectPromptEn": f"Create a small poster about the unit topic “{title}”. Draw one example, label it with three unit words, and present it to a partner.",
                     "projectPromptFa": f"روی کاغذ یک پوستر کوچک دربارهٔ «{title_fa}» بساز. یک نمونه بکش، سه واژهٔ این واحد را اضافه کن و آن را برای هم‌کلاسی‌ات توضیح بده."},
            "culture": {"titleEn": "Curiosity and respect", "titleFa": "کنجکاوی و احترام",
                        "summaryEn": "Ask a kind question and listen to a different answer.",
                        "summaryFa": "با مهربانی سؤال بپرس و به پاسخ متفاوت گوش بده."},
            "values": {"titleEn": "Be curious", "titleFa": "کنجکاو باش", "descriptionEn": "Learning starts with a thoughtful question.",
                       "descriptionFa": "یادگیری با پرسشی سنجیده آغاز می‌شود.", "practicePhraseEn": "Could you tell me more?",
                       "practicePhraseFa": "می‌شود بیشتر برایم بگویی؟", "audioAsset": f"audio/{uid}_value.ogg"},
            "story": {"titleEn": "A small discovery", "titleFa": "یک کشف کوچک", "panels": [
                {"en": "Sam and Mina are learning about " + title.lower() + ".", "fa": "سام و مینا دربارهٔ " + title_fa + " یاد می‌گیرند.", "audioAsset": f"audio/{uid}_story_1.ogg"},
                {"en": "Sam asks the unit question.", "fa": "سام پرسش این واحد را می‌پرسد.", "audioAsset": f"audio/{uid}_story_2.ogg"},
                {"en": "Mina answers with the model sentence.", "fa": "مینا با جملهٔ الگوی درس پاسخ می‌دهد.", "audioAsset": f"audio/{uid}_story_3.ogg"},
                {"en": "Now ask a partner and make the answer true for you.", "fa": "حالا از یک هم‌کلاسی بپرس و پاسخ را با اطلاعات واقعی خودت تغییر بده.", "audioAsset": f"audio/{uid}_story_4.ogg"}],
                "audioAsset": f"audio/{uid}_story_full.ogg", "sourceTag": "EXTRA_PRACTICE"}, "lessons": lessons, "exercises": exercises, "gameIds": ["word_quest", "unit_challenge"],
            "bookAlignment": book_alignment}

def build_checkpoints(pack_id, units, asset_dir, mirror_dir):
    checkpoint_files = []
    for checkpoint_number in range(1, 4):
        start = (checkpoint_number - 1) * 3
        group = units[start:start + 3]
        checkpoint_id = f"{pack_id}_checkpoint_{checkpoint_number:02d}"
        exercises = []
        answers = [row[4] for row in group]
        for offset, row in enumerate(group, 1):
            answer = row[4]
            alternatives = [item for item in answers if item != answer][:3]
            options = [answer] + alternatives
            exercises.append({
                "id": f"{checkpoint_id}_ex{offset:02d}", "unitId": checkpoint_id, "type": "MULTIPLE_CHOICE",
                "promptEn": row[3], "promptEnOnly": row[3], "promptFa": "پاسخ مناسب را انتخاب کن.",
                "options": options, "optionsEn": options, "correctAnswer": answer, "correctAnswerEn": answer,
                "explanationEn": f"A suitable answer is: {answer}",
                "explanationFa": "پاسخ را با صدای بلند بخوان و به الگوی جمله دقت کن.",
                "difficulty": "MEDIUM", "sourceTag": "EXTRA_PRACTICE"
            })
        checkpoint = {
            "id": checkpoint_id, "checkpointNumber": checkpoint_number,
            "titleEn": f"Checkpoint {checkpoint_number}: Units {start + 1}–{start + 3}",
            "titleFa": f"مرور واحدهای {start + 1} تا {start + 3}",
            "coveredUnitIds": [f"{pack_id}_unit_{number:02d}" for number in range(start + 1, start + 4)],
            "canDoStatements": [
                {"en": "I can remember the words and answer a new question from these units.", "fa": "می‌توانم واژه‌ها را به یاد بیاورم و به پرسش تازه پاسخ بدهم."},
            ],
            "exercises": exercises,
        }
        filename = f"checkpoint_{checkpoint_number:02d}.json"
        checkpoint_files.append(filename)
        payload = json.dumps(checkpoint, ensure_ascii=False, indent=2) + "\n"
        (asset_dir / filename).write_text(payload, encoding="utf-8")
        (mirror_dir / filename).write_text(payload, encoding="utf-8")
    return checkpoint_files


def main():
    ASSET.mkdir(parents=True, exist_ok=True); MIRROR.mkdir(parents=True, exist_ok=True)
    files = []
    for n, row in enumerate(UNITS, 1):
        name = f"unit_{n:02d}.json"; files.append(name)
        data = json.dumps(build_unit(n, row), ensure_ascii=False, indent=2) + "\n"
        (ASSET / name).write_text(data, encoding="utf-8"); (MIRROR / name).write_text(data, encoding="utf-8")
    manifest = {"schemaVersion": 3, "appBrand": "Zabanino", "appBrandFa": "زبانینو",
                "referenceBook": "Original companion material informed by American Big English 2 Student Book contents",
                "unitFiles": [f"series/bigenglish-2/{f}" for f in files], "checkpointFiles": [],
                "startersFile": "starters.json", "cutoutsFile": "cutouts.json"}
    data = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    (ASSET / "manifest.json").write_text(data, encoding="utf-8"); (MIRROR / "manifest.json").write_text(data, encoding="utf-8")
    print(f"Wrote {len(files)} original units to {ASSET}")

if __name__ == "__main__": main()
