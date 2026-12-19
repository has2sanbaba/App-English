#!/usr/bin/env python3
"""Build original companion courses for the remaining books in both Dropbox series.

Topic order and grammar aims are informed by the supplied Student Books. All activities,
examples, translations, dialogue, and questions below are original Zabanino material.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from generate_bigenglish2_pack import build_unit
from companion_vocabulary_examples import EXAMPLES

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets/content"
MIRROR = ROOT / "content"

# Row: English title, Persian title, lesson focus, original model question, original answer,
# four vocabulary / meaning pairs. Example sentences are generated as new contextual prompts.
PACKS = {
"be3": ("Big English 3", "bigenglish-3", [
("Wake Up!","بیدار شو!","کارهای روزانه و ترتیب انجام آن‌ها","What do you do before school?","I get dressed and eat breakfast.",[('wake up','بیدار شدن'),('get dressed','لباس پوشیدن'),('feed the cat','به گربه غذا دادن'),('before','پیش از')]),
("A Lot of Jobs!","شغل‌های گوناگون","شغل‌ها و پرسش درباره محل کار","Where does a scientist work?","A scientist works in a laboratory.",[('cashier','صندوقدار'),('farmer','کشاورز'),('nurse','پرستار'),('laboratory','آزمایشگاه')]),
("Working Hard!","با تلاش کار می‌کنیم","کارهای خانه، الزام و عادت‌ها","What do you have to do at home?","I have to make my bed.",[('chore','کار خانه'),('make my bed','مرتب کردن تخت'),('walk the dog','سگ را برای پیاده‌روی بردن'),('sometimes','گاهی')]),
("Amazing Animals","جانوران شگفت‌انگیز","جانوران، زیستگاه و توانایی‌ها","What can an owl do?","It can fly at night.",[('camel','شتر'),('owl','جغد'),('penguin','پنگوئن'),('habitat','زیستگاه')]),
("Wonderful Weather!","آب‌وهوای شگفت‌انگیز","آب‌وهوا، لباس و گذشته/اکنون","What was the weather like yesterday?","It was cool and windy.",[('cloudy','ابری'),('rainy','بارانی'),('windy','بادخیز'),('umbrella','چتر')]),
("Smells Good!","چه بوی خوبی!","حواس و صفت‌های توصیفی","How does the soup taste?","It tastes delicious.",[('smell','بو'),('taste','مزه'),('soft','نرم'),('delicious','خوشمزه')]),
("Fabulous Food!","خوراکی‌های عالی","خوراکی‌ها و some/any","Are there any olives?","Yes, there are some olives.",[('cucumber','خیار'),('lettuce','کاهو'),('olive','زیتون'),('turkey','بوقلمون')]),
("Healthy Living","زندگی سالم","عادت‌های سالم و پرسش در گذشته","Did you get enough sleep?","Yes, I did. I feel ready for the day.",[('exercise','ورزش'),('sleep','خواب'),('drink water','آب نوشیدن'),('healthy','سالم')]),
("School Trips!","گردش‌های مدرسه","مکان‌های دیدنی و روایت تجربهٔ گذشته","Where did your class go?","We went to the science museum.",[('aquarium','آکواریوم'),('art gallery','نگارخانه'),('museum','موزه'),('learned','یاد گرفت')]),
]),
"be4": ("Big English 4", "bigenglish-4", [
("Kids in My Class","دانش‌آموزان کلاس من","توصیف ظاهر و مقایسهٔ آدم‌ها","Who is taller, Mina or Sara?","Mina is taller than Sara.",[('curly','فِر'),('straight','صاف'),('friendly','خوش‌برخورد'),('glasses','عینک')]),
("Our Schedule","برنامهٔ ما","برنامه‌ها، آیندهٔ نزدیک و دفعات انجام کار","How often do you practice music?","I practice twice a week.",[('schedule','برنامهٔ زمانی'),('once a week','هفته‌ای یک بار'),('after school','بعد از مدرسه'),('practice','تمرین کردن')]),
("Food Around the World","غذا در سراسر جهان","خوراکی‌های گوناگون و درخواست مؤدبانه","What would you like to try?","I would like to try rice and beans.",[('noodle soup','سوپ رشته'),('steamed bun','نان بخارپز'),('spicy','تند'),('sour','ترش')]),
("How Do You Feel?","چه احساسی داری؟","بیماری‌های ساده، توصیه و ضمیر بازتابی","What should you do with a sore throat?","You should rest and drink water.",[('allergy','حساسیت'),('fever','تب'),('sore throat','گلودرد'),('rest','استراحت کردن')]),
("Weird and Wild Animals","جانوران عجیب و وحشی","جانوران در خطر و علت‌ها","Why is the forest important?","It is important because animals need a home.",[('endangered','در معرض خطر'),('polluted','آلوده'),('population','جمعیت'),('protect','محافظت کردن')]),
("Life Long Ago","زندگی در گذشته‌های دور","گذشته و عادت‌های پیشین با used to","How did people share news long ago?","They used to write letters.",[('long ago','خیلی وقت پیش'),('oil lamp','چراغ نفتی'),('radio','رادیو'),('operator','اپراتور')]),
("Special Days","روزهای ویژه","جشن‌ها و برنامه‌ریزی برای آینده","What are you going to do on your birthday?","I am going to have a small party.",[('anniversary','سالگرد'),('parade','رژه'),('fireworks','آتش‌بازی'),('celebrate','جشن گرفتن')]),
("Hobbies","سرگرمی‌ها","مجموعه‌ها و صفت‌های برتر","Which hobby is the most relaxing?","Drawing is the most relaxing for me.",[('collection','مجموعه'),('dancer','رقصنده'),('painter','نقاش'),('the biggest','بزرگ‌ترین')]),
("Learning New Things","یادگیری چیزهای تازه","توانایی‌ها، علاقه و یادگرفتن چطور کاری را انجام دهیم","What would you like to learn?","I would like to learn how to build a robot.",[('talent','استعداد'),('bake','پختن'),('skateboard','اسکیت‌سواری کردن'),('learn how to','یادگرفتنِ چگونگیِ انجام')]),
]),
"be5": ("Big English 5", "bigenglish-5", [
("My Interests","علاقه‌های من","علاقه‌ها و اسم‌مصدرها برای سرگرمی","What do you enjoy doing after school?","I enjoy playing chess with my cousin.",[('acting','بازیگری'),('chess club','باشگاه شطرنج'),('orchestra','ارکستر'),('writing','نوشتن')]),
("Family Ties","پیوندهای خانوادگی","رویدادهای زندگی و مقایسهٔ گذشته","When did your aunt move here?","She moved here last spring.",[('graduate','فارغ‌التحصیل شدن'),('retire','بازنشسته شدن'),('relative','خویشاوند'),('move','اسباب‌کشی کردن')]),
("Helping Others","کمک به دیگران","پیشنهاد دادن و برنامه‌ریزی برای یک هدف","How could we help the animal shelter?","We could organize a book sale.",[('donate','کمک مالی یا کالا اهدا کردن'),('raise money','پول جمع کردن'),('poster','پوستر'),('shelter','پناهگاه')]),
("Shopping Around","خرید در شهر","مقایسهٔ قیمت و توصیف اندازه","Which bag is less expensive?","The green bag is less expensive than the red one.",[('craft fair','بازارچهٔ صنایع‌دستی'),('headphones','هدفون'),('expensive','گران'),('large enough','به‌اندازهٔ کافی بزرگ')]),
("Vacation Time","وقت تعطیلات","اتفاق گذشته در جریان و پیوند when/while","What were you doing when it began to rain?","I was hiking when it began to rain.",[('campsite','محل اردو'),('helmet','کلاه ایمنی'),('life jacket','جلیقهٔ نجات'),('while','درحالی‌که')]),
("The Future!","آینده!","پیش‌بینی با will و ضمیرهای کلی","How will people travel in the future?","People will use cleaner buses.",[('driverless car','خودروی خودران'),('smartphone','گوشی هوشمند'),('tablet','تبلت'),('probably','احتمالاً')]),
("What’s That?","این چیست؟","کاربرد وسایل و حدس‌زدن با may/might","What might this old device be?","It might be a small radio.",[('abacus','چرتکه'),('device','دستگاه'),('transistor radio','رادیوی ترانزیستوری'),('wireless','بی‌سیم')]),
("Where Do They Come From?","این‌ها از کجا می‌آیند؟","مواد سازنده و جملهٔ مجهول ساده","What is this scarf made of?","It is made of soft wool.",[('cotton','پنبه'),('rubber','لاستیک'),('wool','پشم'),('material','مادهٔ سازنده')]),
("How Adventurous Are You?","چقدر اهل ماجراجویی هستی؟","تجربه‌های زندگی و انتخاب ترجیحی","Have you ever tried a new food?","Yes, I have. I would rather try fruit first.",[('adventurous','ماجراجو'),('sour','ترش'),('traditional','سنتی'),('rather','ترجیحاً')]),
]),
"be6": ("Big English 6", "bigenglish-6", [
("All About School","همه‌چیز دربارهٔ مدرسه","تجربهٔ آموزشی، already/yet و توصیه","Have you finished your project yet?","Yes, I have already checked it.",[('assignment','تکلیف'),('field trip','گردش آموزشی'),('schedule','برنامهٔ زمانی'),('hand in','تحویل دادن')]),
("Amazing Young People","جوانان شگفت‌انگیز","دستاوردها و مدت زمان با for/since","How long have you played the violin?","I have played it for three years.",[('achievement','دستاورد'),('invent','اختراع کردن'),('tournament','مسابقات'),('publish','منتشر کردن')]),
("Dilemmas","دوراهی‌ها","انتخاب مسئولانه، نتیجه و شرط واقعی","What should you do if you find a wallet?","If I find a wallet, I will try to return it.",[('dilemma','دوراهی'),('honest','درستکار'),('consequence','پیامد'),('return','پس دادن')]),
("Dreams for the Future","رویاهای آینده","برنامه‌ها و پیش‌بینی دربارهٔ آیندهٔ دور","What will you be doing in ten years?","I will be learning a new skill.",[('salary','حقوق'),('career','مسیر شغلی'),('opportunity','فرصت'),('probably','احتمالاً')]),
("If I Could Fly...","اگر می‌توانستم پرواز کنم...","فرض‌های خیالی و شرط نوع دوم","If you could visit any planet, where would you go?","I would visit Mars to learn about it.",[('invisible','نامرئی'),('strength','قدرت'),('lightning speed','سرعت برق‌آسا'),('imagine','تصور کردن')]),
("The Coolest School Subjects","جذاب‌ترین درس‌های مدرسه","مقایسهٔ مقدار با more/less/fewer","Which subject has the most projects?","Science has more projects this term.",[('literature','ادبیات'),('democracy','مردم‌سالاری'),('mammal','پستاندار'),('fewer','تعداد کمتر')]),
("Mysteries!","رازها!","پرسش تأییدی و بیان دانسته/ندانسته","The lights are bright tonight, aren’t they?","Yes, they are. What could cause them?",[('phenomenon','پدیده'),('evidence','مدرک'),('theory','نظریه'),('unsolved','حل‌نشده')]),
("Why Is It Famous?","چرا مشهور است؟","مکان‌های تاریخی، جملهٔ موصولی و مجهول گذشته","Why is this monument well known?","It is famous because it was built long ago.",[('monument','یادمان'),('cathedral','کلیسای جامع'),('mausoleum','آرامگاه'),('landmark','مکان شاخص')]),
("That’s Entertainment!","این است سرگرمی!","گزارش گفتهٔ دیگران با نقل‌قول غیرمستقیم","What did your friend say about the play?","She said that the play was funny.",[('festival','جشنواره'),('premiere','نمایش نخست'),('exhibit','نمایشگاه'),('sequel','دنبالهٔ داستان')]),
]),
"nbf1": ("New Big Fun 1", "newbigfun-1", [
("My Class","کلاس من","وسایل کلاس و پرسش دربارهٔ یک چیز","What is in your school bag?","There is a book and a pencil.",[('book','کتاب'),('pencil','مداد'),('chair','صندلی'),('classroom','کلاس درس')]),
("My Body","بدن من","بخش‌های بدن و جمله‌های ساده","What do you use to see?","I use my eyes to see.",[('eyes','چشم‌ها'),('hands','دست‌ها'),('nose','بینی'),('ears','گوش‌ها')]),
("My Family","خانوادهٔ من","اعضای خانواده و معرفی ساده","Who is this?","This is my sister.",[('mother','مادر'),('father','پدر'),('sister','خواهر'),('brother','برادر')]),
("My Toys","اسباب‌بازی‌های من","اسباب‌بازی‌ها، رنگ و تعداد","How many toy cars do you have?","I have two blue cars.",[('ball','توپ'),('doll','عروسک'),('toy car','ماشین اسباب‌بازی'),('blocks','مکعب‌های بازی')]),
("My Lunch","ناهار من","خوراکی‌ها و بیان دوست‌داشتن","What do you like for lunch?","I like cheese and bread.",[('bread','نان'),('cheese','پنیر'),('apple','سیب'),('milk','شیر')]),
("My Clothes","لباس‌های من","لباس‌ها و توصیف پوشش","What are you wearing today?","I am wearing a red shirt.",[('shirt','پیراهن'),('shoes','کفش'),('hat','کلاه'),('jacket','کاپشن')]),
("Animals","جانوران","جانورهای آشنا و توانایی ساده","What can a bird do?","It can fly.",[('bird','پرنده'),('fish','ماهی'),('rabbit','خرگوش'),('turtle','لاک‌پشت')]),
("My World","دنیای من","خانه، طبیعت و مکان‌های اطراف","Where do you see trees?","I see trees in the park.",[('home','خانه'),('tree','درخت'),('park','پارک'),('garden','باغ')]),
("Show Time!","وقت نمایش!","حرکت‌ها و بیان کاری که انجام می‌دهیم","What are the children doing?","They are dancing together.",[('sing','آواز خواندن'),('dance','رقصیدن'),('clap','دست زدن'),('smile','لبخند زدن')]),
]),
"nbf2": ("New Big Fun 2", "newbigfun-2", [
("My School","مدرسهٔ من","نقش‌های مدرسه و پرسش دربارهٔ افراد","Who helps you find a book?","The librarian helps me.",[('principal','مدیر مدرسه'),('secretary','منشی'),('librarian','کتابدار'),('bus driver','رانندهٔ اتوبوس')]),
("My Senses","حواس من","حواس پنج‌گانه و توصیف تجربه","How does lemon taste?","It tastes sour.",[('smell','بو'),('hear','شنیدن'),('taste','مزه'),('touch','لمس کردن')]),
("My Family","خانوادهٔ من","روابط خانوادگی و توصیف ویژگی‌ها","What does your cousin look like?","My cousin has curly hair.",[('cousin','پسرعمو یا دخترعمو'),('grandparent','پدربزرگ یا مادربزرگ'),('curly','فِر'),('tall','قدبلند')]),
("My Toys","اسباب‌بازی‌های من","اسباب‌بازی‌ها و جای اشیا","Where is the kite?","It is next to the box.",[('kite','بادبادک'),('puzzle','پازل'),('next to','کنار'),('under','زیر')]),
("Food","خوراکی‌ها","خوراکی‌ها و ترجیح‌های ساده","Do you like carrots?","Yes, I do. They are crunchy.",[('carrot','هویج'),('rice','برنج'),('banana','موز'),('crunchy','ترد')]),
("My Clothes","لباس‌های من","لباس و توصیف رنگ و اندازه","What is he wearing?","He is wearing a green sweater.",[('sweater','پلیور'),('boots','چکمه'),('skirt','دامن'),('gloves','دستکش')]),
("Animals","جانوران","جانوران و کارهایی که می‌توانند انجام دهند","Can a monkey climb?","Yes, it can climb trees.",[('monkey','میمون'),('elephant','فیل'),('parrot','طوطی'),('climb','بالا رفتن')]),
("My World","دنیای من","طبیعت و مشاهدهٔ محیط","What can you see in the forest?","I can see tall trees and birds.",[('forest','جنگل'),('river','رودخانه'),('mountain','کوه'),('quiet','ساکت')]),
("Show Time!","وقت نمایش!","فعالیت‌های نمایشی و پرسش‌وپاسخ","What is your character doing?","My character is looking for a friend.",[('character','شخصیت'),('costume','لباس نمایشی'),('stage','صحنه'),('pretend','وانمود کردن')]),
]),
"nbf3": ("New Big Fun 3", "newbigfun-3", [
("At School","در مدرسه","افراد و مکان‌های مدرسه","Who is in the office?","The secretary is in the office.",[('office','دفتر'),('principal','مدیر مدرسه'),('janitor','سرایدار'),('playground','زمین بازی')]),
("Feelings","احساس‌ها","احساس‌ها و دلیل آن‌ها","How do you feel today?","I feel proud because I helped my team.",[('excited','هیجان‌زده'),('worried','نگران'),('proud','مفتخر'),('tired','خسته')]),
("Home","خانه","اتاق‌ها و کارهای روزمره","Where is your family?","They are in the kitchen.",[('kitchen','آشپزخانه'),('bedroom','اتاق خواب'),('living room','اتاق نشیمن'),('bathroom','حمام')]),
("Recycle","بازیافت","مواد، زباله و کارهای مسئولانه","What can we recycle?","We can recycle paper and bottles.",[('recycle','بازیافت کردن'),('paper','کاغذ'),('bottle','بطری'),('clean','تمیز')]),
("Eating Out","غذاخوردن بیرون","رستوران و سفارش مؤدبانه","What would you like to order?","I would like a vegetable sandwich.",[('menu','منو'),('order','سفارش دادن'),('waiter','پیشخدمت'),('sandwich','ساندویچ')]),
("Our Things","وسایل ما","وسایل شخصی و مالکیت","Whose backpack is this?","It is mine; my name is on it.",[('backpack','کوله‌پشتی'),('umbrella','چتر'),('mine','مال من'),('belong','تعلق داشتن')]),
("Animals","جانوران","جانوران و ویژگی‌هایشان","What does a giraffe eat?","It eats leaves from tall trees.",[('giraffe','زرافه'),('leaves','برگ‌ها'),('feathers','پرها'),('wild','وحشی')]),
("Places","مکان‌ها","مکان‌های شهر و مسیرپرسیدن","How can we get to the library?","Walk straight and turn left.",[('library','کتابخانه'),('museum','موزه'),('straight','مستقیم'),('turn left','به چپ بپیچ')]),
("Show Time!","وقت نمایش!","داستان‌گویی و شرح رویدادها","What happens at the end?","The friends solve the problem together.",[('beginning','آغاز'),('problem','مشکل'),('solve','حل کردن'),('ending','پایان')]),
]),
}

def make_row(unit, pack_id, unit_number):
    title, title_fa, focus, question, answer, words = unit
    examples = EXAMPLES[pack_id][unit_number - 1]
    word_keys = {word for word, _meaning in words}
    if word_keys != set(examples):
        missing = sorted(word_keys - set(examples))
        extra = sorted(set(examples) - word_keys)
        raise ValueError(f"{pack_id} unit {unit_number}: example coverage mismatch; missing={missing}, extra={extra}")
    enriched = []
    for word, meaning in words:
        example_en, example_fa = examples[word]
        enriched.append((word, meaning, example_en, example_fa))
    return (title, title_fa, focus, question, answer, enriched)

def build_pack(pack_id, title, folder, units):
    asset_dir = ASSETS / "series" / folder
    mirror_dir = MIRROR / "series" / folder
    asset_dir.mkdir(parents=True, exist_ok=True)
    mirror_dir.mkdir(parents=True, exist_ok=True)
    unit_files = []
    for number, raw in enumerate(units, 1):
        filename = f"unit_{number:02d}.json"
        unit_files.append(filename)
        content = json.dumps(build_unit(number, make_row(raw, pack_id, number), pack_id=pack_id), ensure_ascii=False, indent=2) + "\n"
        (asset_dir / filename).write_text(content, encoding="utf-8")
        (mirror_dir / filename).write_text(content, encoding="utf-8")
    manifest = {"schemaVersion": 3, "appBrand": "Zabanino", "appBrandFa": "زبانینو",
                "referenceBook": f"Original companion material informed by {title} Student Book contents",
                "unitFiles": [f"series/{folder}/{name}" for name in unit_files], "checkpointFiles": [],
                "startersFile": "starters.json", "cutoutsFile": "cutouts.json"}
    payload = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    (asset_dir / "manifest.json").write_text(payload, encoding="utf-8")
    (mirror_dir / "manifest.json").write_text(payload, encoding="utf-8")
    return f"series/{folder}/manifest.json"

def main():
    for pack_id, (title, folder, units) in PACKS.items():
        if len(units) != 9:
            raise ValueError(f"{pack_id} must have nine units")
        path = build_pack(pack_id, title, folder, units)
        print(f"Generated {title}: {path}")

if __name__ == "__main__":
    main()
