# راهنمای راه‌اندازی ارسال خصوصی گزارش خطا و پیشنهاد (Cloudflare Worker)

در **زبانینو (Zabanino v3.0.0)** (`app.zabanino.kids`)، بخش **«گزارش خطا و پیشنهاد خصوصی»** به‌گونه‌ای طراحی شده است که پیام‌های کاربران **هرگز در مخزن عمومی گیت‌هاب نمایش داده نشوند**.
کاربر گزارش را داخل برنامه ثبت می‌کند؛ برنامه آن را با رمزنگاری HTTPS و یک کلید اختصاصی به سرور واسط شما (Cloudflare Worker رایگان) می‌فرستد و سرور واسط به‌صورت خودکار یک Issue داخل **مخزن کاملاً خصوصی (Private Repo)** شما می‌سازد.

---

## روش اول (پیشنهادی): استقرار خودکار تک‌کلیک روی Cloudflare

با کلیک روی دکمه زیر، کلودفلر به‌صورت کاملاً خودکار پوشه [`backend/feedback-relay/`](../backend/feedback-relay/) را به حساب Cloudflare شما منتقل می‌کند، کد Worker را آپلود می‌نماید و **در همان صفحه استقرار، فیلدهای متغیر محیطی و کلیدهای محرمانه (Secrets) را از شما می‌پرسد**:

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

> لینک مستقیم استقرار خودکار (برای کپی یا باز کردن در تب جدید):
> `https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay`

### پیش‌نیاز ۵ دقیقه‌ای قبل از کلیک روی دکمه استقرار

#### ۱. ساخت یک مخزن خصوصی (Private) در گیت‌هاب
1. در GitHub یک مخزن **Private** جدید بسازید؛ مثلاً: `has2sanbaba/zabanino-private-feedback`.
2. مطمئن شوید گزینه **Visibility = Private** فعال باشد تا هیچ‌کس جز شما گزارش‌ها را نبیند.

#### ۲. ساخت توکن محدود (Fine-Grained Personal Access Token)
1. در GitHub به مسیر **Settings → Developer settings → Personal access tokens → Fine-grained tokens** بروید.
2. گزینه **Only select repositories** را روی همان مخزن خصوصی (`zabanino-private-feedback`) قرار دهید.
3. در بخش **Repository permissions**، فقط مجوز **Issues → Read and write** را فعال کنید (هیچ مجوز دیگری لازم نیست!).
4. توکن تولیدشده را کپی کرده و در جای امن نگه دارید (این مقدار برای `GITHUB_TOKEN` است).

#### ۳. انتخاب یک کلید محرمانه تصادفی (`APP_INTAKE_KEY`)
یک رشته تصادفی حداقل ۳۲ کاراکتری بسازید (مثلاً با دستور `openssl rand -hex 24` یا یک رمزساز امن). این کلید تضمین می‌کند فقط اپلیکیشن زبانینو بتواند به Worker شما پیام بفرستد.

---

### وارد کردن متغیرها و کلیدهای محرمانه هنگام کلیک روی دکمه Deploy to Cloudflare

وقتی روی دکمه **Deploy to Cloudflare** کلیک می‌کنید:
1. وارد حساب رایگان Cloudflare خود شوید و اتصال GitHub را تأیید کنید.
2. Cloudflare به‌طور خودکار فایل‌های `wrangler.toml`، `.dev.vars.example` و `package.json` را می‌خواند و فرم تنظیمات زیر را نمایش می‌دهد:

| نام فیلد در فرم Cloudflare | نوع | چه مقداری وارد کنید؟ |
| --- | --- | --- |
| **`PRIVATE_GITHUB_REPO`** | Environment Variable | نام مخزن **خصوصی** شما با قالب `owner/repo` (مثلاً `has2sanbaba/zabanino-private-feedback`). **هرگز مخزن عمومی برنامه را وارد نکنید!** |
| **`GITHUB_TOKEN`** | Encrypted Secret (محرمانه) | توکن Fine-Grained گیت‌هاب که در گام ۲ ساختید (فقط با دسترسی `Issues: Read and write` روی مخزن خصوصی). |
| **`APP_INTAKE_KEY`** | Encrypted Secret (محرمانه) | همان کلید تصادفی ۳۲ کاراکتری که در گام ۳ ساختید. |

3. روی **Create and deploy** کلیک کنید!
4. پس از پایان استقرار (کمتر از ۱ دقیقه)، آدرس Worker شما ساخته می‌شود؛ مثلاً:
   ```text
   https://zabanino-private-feedback-relay.<subdomain>.workers.dev
   ```
5. برای اطمینان از سلامت و پیکربندی صحیح Worker، آدرس `/health` را در مرورگر باز کنید:
   ```text
   https://zabanino-private-feedback-relay.<subdomain>.workers.dev/health
   ```
   اگر همه کلیدها درست وارد شده باشند، خروجی زیر را می‌بینید (بدون افشای هیچ کلیدی):
   ```json
   {"ok":true,"service":"zabanino-private-feedback-relay","version":"3.0.0","configured":true}
   ```

> **نکتهٔ ارسال گزارش:** نسخهٔ Worker گزارش را بدون وابستگی به برچسب‌های ازپیش‌ساخته‌شده در مخزن ثبت می‌کند؛ دسته‌بندی در عنوان و متن Issue باقی می‌ماند. هر بار که کد `backend/feedback-relay/worker.js` را تغییر می‌دهید، Worker را دوباره با `cd backend/feedback-relay && npx wrangler deploy` مستقر کنید. اگر برنامه پاسخ تأییدشده دریافت نکند، گزارش در صف دستگاه باقی می‌ماند و رابط برنامه خطای پیکربندی/اتصال را نشان می‌دهد.

---

## اتصال نهایی Worker به بیلدهای APK در GitHub Actions

در مخزن اصلی `has2sanbaba/App-English` به مسیر زیر بروید:
**Settings → Secrets and variables → Actions → New repository secret**

و دو Secret زیر را ثبت کنید:

| نام Secret در GitHub Actions | مقدار |
| --- | --- |
| `ZABANINO_FEEDBACK_ENDPOINT_URL` | آدرس HTTPS سرور کلودفلر (مثلاً `https://zabanino-private-feedback-relay.<subdomain>.workers.dev`؛ workflow هم آدرس پایه و هم آدرسی که به `/health` ختم شود را می‌پذیرد) |
| `ZABANINO_FEEDBACK_APP_KEY` | دقیقاً همان کلید محرمانه `APP_INTAKE_KEY` که در Cloudflare ثبت کردید |

از این پس، هر Release ساخته‌شده توسط `.github/workflows/android-release.yml` به‌صورت خودکار و امن این مقادیر را داخل `BuildConfig` قرار می‌دهد. پیش از ساخت APK، workflow درخواست آزمایشیِ بی‌اثر و احراز‌شده به `/health` می‌فرستد تا دسترسی، پیکربندی رله و تطبیق کلید برنامه با Worker را بررسی کند؛ این بررسی هیچ Issue یا گزارشی نمی‌سازد. فقط اگر همه‌چیز آماده باشد انتشار ادامه می‌یابد؛ بنابراین بیلدِ بدون امکان ارسال گزارش منتشر نمی‌شود. پس از هر تغییر کلید یا آدرس، APK جدید بسازید و روی دستگاه نصب کنید.

---

## روش دوم (دستی با Wrangler CLI)

اگر ترجیح می‌دهید از ترمینال محلی مستقر کنید:

```bash
cd backend/feedback-relay
npm install
npx wrangler login
npx wrangler secret put GITHUB_TOKEN
npx wrangler secret put APP_INTAKE_KEY
npx wrangler deploy
```

*(در صورت نیاز به تغییر نام مخزن خصوصی، مقدار `PRIVATE_GITHUB_REPO` در `backend/feedback-relay/wrangler.toml` را ویرایش کنید.)*

---

## اگر سرور واسط تنظیم نشده باشد یا کاربر آفلاین باشد چه می‌شود؟

زبانینو کاملاً **آفلاین‌محور (Offline-First)** است:
- اگر هنوز Secretها تنظیم نشده باشند یا گوشی به اینترنت متصل نباشد، گزارش کودک/والدین به‌صورت امن در پایگاه‌داده محلی Room (**صف آفلاین امن**) ذخیره می‌شود.
- کاربر هر زمان که خواست می‌تواند با یک لمس روی **«تلاش مجدد»** آن را دوباره ارسال کند، یا با دکمه **«اشتراک خصوصی»** متن گزارش را بدون اطلاعات شخصی کودک از طریق ایمیل/پیام‌رسان دلخواه مستقیماً برای توسعه‌دهنده بفرستد.
- پیام‌ها **هرگز** در مخزن عمومی گیت‌هاب منتشر نمی‌شوند.
