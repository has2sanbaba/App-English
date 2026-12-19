# Zabanino Private Feedback Relay — Setup Guide (English / فارسی)

This guide configures the optional private feedback path used by Zabanino Android releases. Reports are sent over HTTPS to a Cloudflare Worker, which creates an issue in a **private GitHub repository**. They must never be routed to the public application repository.

> **Never commit or share credentials.** `GITHUB_TOKEN`, `APP_INTAKE_KEY`, and the matching GitHub Actions app key are secrets. Do not put real values in source files, screenshots, chat, issue comments, or command output. The checked-in `.dev.vars.example` contains placeholders only; copy it to the ignored local `.dev.vars` file for local development.

## What you need

- A Cloudflare account with Workers enabled and a `workers.dev` subdomain.
- A dedicated **private** GitHub repository for the inbox, for example `OWNER/zabanino-private-feedback`.
- A GitHub fine-grained personal access token scoped only to that repository with **Issues: Read and write** and **Contents: Read and write** permissions.
- A cryptographically random shared key of at least 32 characters. Generate one locally, for example with `openssl rand -hex 32`. Keep it private.
- The repository's GitHub Actions secrets configured before publishing a release.

## 1. Create the private GitHub inbox and token

1. Create a new GitHub repository and set its visibility to **Private**. Do not use `has2sanbaba/App-English` or any public repository as the inbox.
2. In GitHub, open **Settings → Developer settings → Personal access tokens → Fine-grained tokens** and create a token.
3. Restrict repository access to only the private inbox repository. Under **Repository permissions**, grant **Issues: Read and write** and **Contents: Read and write**. Do not grant unrelated permissions.
4. Copy the token once into a secure password manager. It will be entered as the Worker secret `GITHUB_TOKEN`; do not put it in `wrangler.toml` or commit it.
5. Generate a separate random key (32+ characters) for `APP_INTAKE_KEY`. The exact same value must later be configured as GitHub Actions secret `ZABANINO_FEEDBACK_APP_KEY`.

## 2. Deploy the Cloudflare Worker

The Worker source and Wrangler configuration live in [`backend/feedback-relay/`](../backend/feedback-relay/). The checked-in `wrangler.toml` has a sample private inbox name; edit `PRIVATE_GITHUB_REPO` to your own `OWNER/REPO` before deploying. This is a non-secret variable. Never point it at a public repository.

### Option A — Wrangler CLI (recommended, explicit setup)

Install Node.js/npm, then run:

```sh
cd backend/feedback-relay
npm install
npm test
npx wrangler login
```

Edit `wrangler.toml` and set the private inbox:

```toml
[vars]
PRIVATE_GITHUB_REPO = "OWNER/zabanino-private-feedback"
```

Add the two encrypted Worker secrets. Wrangler prompts for each value; enter the GitHub token and random shared key without putting either value in the command itself:

```sh
npx wrangler secret put GITHUB_TOKEN
npx wrangler secret put APP_INTAKE_KEY
npx wrangler deploy
```

Keep the deploy output's `workers.dev` URL. It will look like `https://<worker-name>.<your-subdomain>.workers.dev`.

### Option B — Cloudflare dashboard / deploy button

You may use the Cloudflare deploy button below to import the Worker source, or create/deploy the Worker through the Cloudflare dashboard. Confirm the source is from this repository's `backend/feedback-relay` directory and set the runtime configuration explicitly; do not assume the button imports `.dev.vars.example` as encrypted production secrets.

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

In the Worker settings, configure:

- **Variable** `PRIVATE_GITHUB_REPO` = your private inbox in `OWNER/REPO` form.
- **Encrypted secrets** `GITHUB_TOKEN` and `APP_INTAKE_KEY` = the values created above.

Save the settings and deploy the Worker. For later source changes, deploy the updated Worker again.

## 3. Verify the deployed relay

Open `https://<worker-name>.<your-subdomain>.workers.dev/health` in a browser. A healthy, configured Worker returns JSON similar to:

```json
{"ok":true,"service":"zabanino-private-feedback-relay","version":"3.1.0","configured":true}
```

The GET health endpoint confirms that required configuration exists. The authenticated `POST /health` preflight checks the shared key and confirms that the inbox repository exists and is private; it creates no issue. It cannot verify the token's `Contents: write` permission, so run the live smoke test after updating the token. The Worker rejects missing/wrong keys and misconfigured requests. Never paste the key into a URL or publish it in logs.

## 4. Configure GitHub Actions for Android releases

In the **application repository** (`has2sanbaba/App-English`), open **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret name | Value |
| --- | --- |
| `ZABANINO_FEEDBACK_ENDPOINT_URL` | The HTTPS Worker base URL, e.g. `https://<worker-name>.<your-subdomain>.workers.dev`. A URL ending in `/health` is also accepted; before sending an actual report, the Android client removes that suffix because `POST /health` is only a preflight route. |
| `ZABANINO_FEEDBACK_APP_KEY` | The exact same random key configured in Cloudflare as `APP_INTAKE_KEY`. |

These values are consumed by `.github/workflows/android-release.yml` and injected into the release build configuration. Before building/publishing, the workflow checks that both secrets exist, the URL is HTTPS, and an authenticated `POST /health` succeeds. This preflight does **not** submit a report or create a GitHub issue. A release stops if the relay is not ready. After changing the endpoint or shared key, configure both sides consistently and build/install a new APK.

Do not add these credentials to repository variables, checked-in Gradle files, `local.properties`, or a public build artifact. Keep the GitHub token only in the Cloudflare Worker secret store; the Android app receives the shared intake key, never the GitHub token.

### Run the live end-to-end smoke test

For a real submission check (including the Worker-to-GitHub permissions that the health preflight cannot verify), open **Actions → Private Feedback Relay — Live Smoke Test → Run workflow** in the application repository and run it from `main`. It reads the same `ZABANINO_FEEDBACK_ENDPOINT_URL` and `ZABANINO_FEEDBACK_APP_KEY` secrets used by releases and invokes the Android app's `PrivateFeedbackClient` itself. It sends one clearly labeled synthetic report and a tiny generated PNG through the deployed Worker; each successful run creates an issue and a private attachment file in the inbox. No user data is included, and neither the app key nor the report payload is printed. Avoid repeated runs unless needed; close the synthetic issue after checking it if you want to keep the inbox tidy.

This live test is distinct from the release `POST /health` preflight: health confirms configuration and app-key authentication without creating an issue, while the smoke test exercises the actual report path and verifies the returned `ZBN-…` reference. If it fails, check the Action result and the Worker logs for the sanitized upstream status/request ID; do not copy secrets or report text into logs or comments.

## 5. Local Worker development and tests

For local development, create `backend/feedback-relay/.dev.vars` from the example file and enter local test credentials there. `.dev.vars` must remain untracked/ignored; never overwrite the example with real values. `npm test` runs mocked Worker tests only; it does not send a live report or create an issue. `npm run dev` starts a local Worker that can create a real issue if you submit a report using valid local credentials.

```sh
cd backend/feedback-relay
cp .dev.vars.example .dev.vars
# Edit .dev.vars with local-only values; edit wrangler.toml's PRIVATE_GITHUB_REPO too.
npm install
npm test
npm run dev
```

Use the local URL printed by Wrangler to test. The local Worker needs valid credentials to create an actual issue; use a private test inbox and a narrowly scoped token. Do not submit real children's personal information during testing. Stop the dev server when finished.

## Privacy, behavior, and troubleshooting

- Reports are sent to the configured Worker and routed to the configured private GitHub inbox. The relay code does not create issues in the public app repository unless an operator incorrectly configures `PRIVATE_GITHUB_REPO`.
- The Android client uses HTTPS and an app intake key. The GitHub token stays on the Worker and is never bundled into the APK.

- Attachments are stored as files in the private inbox repository using GitHub Contents API, then linked from the private issue. The app permits up to 3 files (1 MiB each, 3 MiB total): PNG/JPG/JPEG/GIF, PDF, TXT/LOG, JSON, CSV. User-selected files are first copied to app-private storage for offline retries; after confirmed delivery, local copies are removed.
- Uploaded attachments remain in the private repository's Git history until a maintainer removes them. If issue creation fails after a file commit, the Worker tries to remove the file from the branch tip, but its blob can remain in Git history. Repository access controls the links; never make the inbox public. The token is never included in the APK.
- The Worker accepts authenticated JSON `POST` requests, limits payload size, and does not log report contents or secrets. Its health responses do not disclose credentials or repository details.
- If the relay is unavailable, the app's feedback flow can report a submission failure; use its retry option when available. A release workflow failure is a configuration gate, not a submitted user report.
- **`configured: false` on GET `/health`:** check the Worker variable and both encrypted secrets, then redeploy/restart as appropriate.
- **Authenticated release preflight fails:** confirm `ZABANINO_FEEDBACK_ENDPOINT_URL` is the correct HTTPS Worker URL, both app/Worker keys match exactly, the latest Worker is deployed, and `POST /health` is supported.
- **Issue creation fails:** ensure the repository exists, is private, is spelled exactly as `OWNER/REPO`, and the fine-grained token is unexpired and has **Issues: Read and write** and **Contents: Read and write** access to that repository. Check Cloudflare Worker logs for the sanitized upstream status/request ID; do not log or share report bodies or secrets.
- **No production secrets are set:** configure them in Cloudflare and GitHub Actions as above. Do not put secret values in this document or commit them to the repository.

---

# راهنمای فارسی راه‌اندازی رلهٔ خصوصی گزارش‌ها

این راهنما مسیر اختیاری ارسال گزارش در نسخه‌های اندروید زبانینو را توضیح می‌دهد. گزارش از طریق HTTPS به Cloudflare Worker فرستاده می‌شود و Worker آن را به شکل Issue در یک مخزن گیت‌هاب **خصوصی** ثبت می‌کند. مقصد گزارش‌ها هرگز نباید مخزن عمومی برنامه باشد.

> **اطلاعات محرمانه را منتشر یا commit نکنید.** مقدارهای `GITHUB_TOKEN`، `APP_INTAKE_KEY` و کلید متناظر GitHub Actions محرمانه‌اند. آن‌ها را در فایل‌های کد، تصویر، گفتگو، گزارش خطا یا خروجی فرمان قرار ندهید. فایل `.dev.vars.example` فقط نمونه و دارای مقدارهای جایگزین است؛ برای توسعهٔ محلی آن را به `.dev.vars` کپی کنید. فایل واقعی `.dev.vars` نباید وارد Git شود.

## پیش‌نیازها

- حساب Cloudflare با دسترسی Workers و یک زیردامنهٔ `workers.dev`.
- یک مخزن GitHub جداگانه و **خصوصی** برای دریافت گزارش‌ها؛ مثلاً `OWNER/zabanino-private-feedback`.
- توکن Fine-grained گیت‌هاب که فقط به همان مخزن دسترسی داشته و مجوزهای **Issues: Read and write** و **Contents: Read and write** داشته باشد.
- یک کلید تصادفی امن با حداقل ۳۲ نویسه؛ می‌توانید آن را به‌صورت محلی با `openssl rand -hex 32` بسازید. کلید را محرمانه نگه دارید.
- تنظیم Secretهای GitHub Actions در مخزن برنامه، پیش از انتشار نسخه.

## ۱. ساخت صندوق خصوصی گزارش‌ها و توکن

1. در GitHub مخزنی تازه بسازید و سطح دسترسی آن را **Private** قرار دهید. از مخزن عمومی `has2sanbaba/App-English` برای صندوق گزارش استفاده نکنید.
2. به **Settings → Developer settings → Personal access tokens → Fine-grained tokens** بروید و توکن جدید بسازید.
3. دسترسی توکن را فقط به مخزن خصوصی صندوق گزارش محدود کنید. در **Repository permissions** مجوزهای **Issues: Read and write** و **Contents: Read and write** را بدهید؛ مجوز نامرتبط دیگری لازم نیست.
4. توکن را فقط یک‌بار در password manager امن ذخیره کنید. این مقدار برای Secret به نام `GITHUB_TOKEN` در Worker است؛ آن را در `wrangler.toml` یا Git commit نکنید.
5. کلید تصادفی جداگانه‌ای با حداقل ۳۲ نویسه برای `APP_INTAKE_KEY` بسازید. همین مقدار باید بعداً عیناً در GitHub Actions با نام `ZABANINO_FEEDBACK_APP_KEY` ثبت شود.

## ۲. استقرار Cloudflare Worker

کد Worker و تنظیم Wrangler در [`backend/feedback-relay/`](../backend/feedback-relay/) قرار دارند. در `wrangler.toml` مقدار نمونهٔ صندوق خصوصی را با مخزن خود به صورت `OWNER/REPO` جایگزین کنید. این متغیر محرمانه نیست، اما حتماً باید به مخزن خصوصی اشاره کند، نه مخزن عمومی.

### روش الف — Wrangler CLI (پیشنهادی)

Node.js و npm را نصب کنید، سپس:

```sh
cd backend/feedback-relay
npm install
npm test
npx wrangler login
```

در `wrangler.toml` تنظیم کنید:

```toml
[vars]
PRIVATE_GITHUB_REPO = "OWNER/zabanino-private-feedback"
```

دو Secret رمزگذاری‌شده را ثبت کنید. Wrangler هنگام اجرای هر فرمان مقدار را از شما می‌پرسد؛ خود مقدار محرمانه را در متن فرمان ننویسید:

```sh
npx wrangler secret put GITHUB_TOKEN
npx wrangler secret put APP_INTAKE_KEY
npx wrangler deploy
```

آدرس `workers.dev` نمایش‌داده‌شده پس از استقرار را نگه دارید؛ قالب آن شبیه `https://<worker-name>.<your-subdomain>.workers.dev` است.

### روش ب — داشبورد Cloudflare یا دکمهٔ استقرار

می‌توانید از دکمهٔ زیر برای واردکردن کد Worker استفاده کنید یا Worker را از داشبورد Cloudflare بسازید. اطمینان حاصل کنید که کد از پوشهٔ `backend/feedback-relay` همین مخزن آمده و تنظیمات runtime را خودتان کامل می‌کنید؛ فرض نکنید دکمهٔ استقرار فایل `.dev.vars.example` را به‌عنوان Secret رمزگذاری‌شدهٔ production وارد می‌کند.

[![استقرار در Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

در تنظیمات Worker این موارد را ثبت کنید:

- متغیر **`PRIVATE_GITHUB_REPO`** = نام مخزن خصوصی با قالب `OWNER/REPO`.
- Secretهای رمزگذاری‌شدهٔ **`GITHUB_TOKEN`** و **`APP_INTAKE_KEY`** = مقدارهایی که در مرحلهٔ قبل ساختید.

تنظیمات را ذخیره و Worker را Deploy کنید. پس از تغییر کد Worker نیز نسخهٔ به‌روز را دوباره Deploy کنید.

## ۳. بررسی سلامت رله

در مرورگر آدرس `https://<worker-name>.<your-subdomain>.workers.dev/health` را باز کنید. پاسخ Worker تنظیم‌شده شبیه این است:

```json
{"ok":true,"service":"zabanino-private-feedback-relay","version":"3.1.0","configured":true}
```

درخواست GET سلامت فقط وجود تنظیمات را نشان می‌دهد. پیش‌آزمایی احراز هویت‌شدهٔ `POST /health` کلید برنامه را می‌سنجد و وجود/خصوصی‌بودن صندوق را با GitHub بررسی می‌کند؛ هیچ گزارشی ثبت نمی‌کند. این بررسی مجوز `Contents: write` را آزمایش نمی‌کند، پس پس از ارتقای توکن، آزمون زنده را اجرا کنید. Worker درخواست‌های فاقد کلید صحیح یا پیکربندی ناقص را رد می‌کند. کلید را در URL قرار ندهید و در log منتشر نکنید.

## ۴. تنظیم GitHub Actions برای انتشار اندروید

در مخزن **برنامه** (`has2sanbaba/App-English`) به **Settings → Secrets and variables → Actions → New repository secret** بروید و این دو Secret را بسازید:

| نام Secret | مقدار |
| --- | --- |
| `ZABANINO_FEEDBACK_ENDPOINT_URL` | آدرس پایهٔ HTTPS مربوط به Worker؛ مثلاً `https://<worker-name>.<your-subdomain>.workers.dev`. آدرسی که به `/health` ختم شود هم پذیرفته می‌شود؛ برنامه پیش از ارسال گزارش واقعی این پسوند را حذف می‌کند، چون `POST /health` فقط برای پیش‌آزمایی است. |
| `ZABANINO_FEEDBACK_APP_KEY` | دقیقاً همان کلیدی که در Cloudflare برای `APP_INTAKE_KEY` ثبت کردید. |

این مقدارها در `.github/workflows/android-release.yml` مصرف و در تنظیمات build انتشار قرار می‌گیرند. Workflow پیش از ساخت/انتشار بررسی می‌کند هر دو Secret موجود باشند، آدرس HTTPS باشد و درخواست احراز هویت‌شدهٔ `POST /health` موفق شود. این پیش‌آزمایی گزارش ارسال نمی‌کند و Issue نمی‌سازد. اگر رله آماده نباشد انتشار متوقف می‌شود. پس از عوض‌کردن URL یا کلید، هر دو سمت را هماهنگ کنید و APK جدید بسازید و نصب کنید.

توکن GitHub را فقط در Secretهای Cloudflare نگه دارید؛ هرگز آن را وارد APK نکنید. کلید رله را در فایل‌های Gradle، `local.properties`، متغیر عمومی یا artifact قابل انتشار قرار ندهید.

### اجرای آزمون زندهٔ انتها به انتها

برای بررسی ارسال واقعی گزارش (از جمله مجوز Worker برای ساخت Issue که پیش‌آزمایی سلامت آن را نمی‌سنجد)، در مخزن برنامه به **Actions → Private Feedback Relay — Live Smoke Test → Run workflow** بروید و آن را از شاخهٔ `main` اجرا کنید. این آزمون همان Secretهای `ZABANINO_FEEDBACK_ENDPOINT_URL` و `ZABANINO_FEEDBACK_APP_KEY` را می‌خواند و خود `PrivateFeedbackClient` برنامهٔ اندروید را اجرا می‌کند. یک گزارش ساختگی و مشخص به همراه PNG کوچکِ تولیدشده به Worker مستقرشده می‌فرستد؛ هر اجرای موفق یک Issue و یک فایل پیوست خصوصی در صندوق می‌سازد. هیچ اطلاعات کاربری در گزارش نیست و کلید برنامه یا متن گزارش در log چاپ نمی‌شود. از اجرای پیاپی و غیرضروری خودداری کنید؛ در صورت تمایل پس از بررسی، Issue ساختگی را ببندید تا صندوق مرتب بماند.

این آزمون زنده با پیش‌آزمایی `POST /health` انتشار متفاوت است: درخواست سلامت، وجود تنظیمات و احراز هویت کلید برنامه را بدون ساخت Issue بررسی می‌کند؛ آزمون زنده مسیر واقعی گزارش را می‌پیماید و دریافت شناسهٔ `ZBN-…` را تأیید می‌کند. اگر آزمون شکست خورد، نتیجهٔ Action و logهای Worker را برای وضعیت پالایش‌شده و request ID بررسی کنید؛ Secret یا متن گزارش را در log و دیدگاه‌ها کپی نکنید.

## ۵. توسعه و آزمون محلی Worker

برای اجرای محلی، از فایل نمونه یک فایل `backend/feedback-relay/.dev.vars` بسازید و مقدارهای آزمایشی را فقط در فایل محلی وارد کنید. فایل `.dev.vars` باید از Git خارج بماند؛ فایل نمونه را با اطلاعات واقعی بازنویسی نکنید. دستور `npm test` فقط تست‌های Worker با پاسخ‌های شبیه‌سازی‌شده را اجرا می‌کند؛ نه گزارش زنده می‌فرستد و نه Issue می‌سازد. دستور `npm run dev` Worker محلی را اجرا می‌کند؛ اگر با credential معتبر محلی گزارشی به آن بفرستید، ممکن است Issue واقعی بسازد.

```sh
cd backend/feedback-relay
cp .dev.vars.example .dev.vars
# .dev.vars را فقط برای محیط محلی و PRIVATE_GITHUB_REPO در wrangler.toml را تنظیم کنید.
npm install
npm test
npm run dev
```

برای آزمون، از آدرس محلی‌ای که Wrangler چاپ می‌کند استفاده کنید. ساخت Issue واقعی به credential معتبر نیاز دارد؛ صندوق آزمایشی خصوصی و توکن محدود استفاده کنید. هنگام آزمون اطلاعات شخصی واقعی کودکان را نفرستید. پس از پایان، سرور توسعه را متوقف کنید.

## حریم خصوصی، رفتار و رفع اشکال

- گزارش‌ها به Worker تنظیم‌شده ارسال و به صندوق خصوصی تنظیم‌شده هدایت می‌شوند. کد رله به مخزن عمومی برنامه Issue نمی‌سازد، مگر آنکه مدیر به‌اشتباه `PRIVATE_GITHUB_REPO` را روی مخزن عمومی تنظیم کند.
- برنامهٔ اندروید از HTTPS و کلید ورودی برنامه استفاده می‌کند. توکن GitHub روی Worker می‌ماند و داخل APK قرار نمی‌گیرد.
- پیوست‌ها با Contents API در مخزن خصوصی ذخیره و پیوندشان در Issue خصوصی درج می‌شود. حداکثر ۳ فایل (هرکدام ۱ مگابایت، مجموعاً ۳ مگابایت) از نوع PNG/JPG/JPEG/GIF، PDF، TXT/LOG، JSON یا CSV پذیرفته می‌شود. فایل انتخاب‌شده ابتدا در فضای خصوصی برنامه نگه‌داری می‌شود تا ارسال آفلاین قابل retry باشد؛ پس از تأیید ارسال، نسخهٔ محلی حذف می‌شود.
- فایل‌های آپلودشده در تاریخچهٔ Git مخزن خصوصی می‌مانند. اگر ساخت Issue پس از commit پیوست شکست بخورد، Worker برای حذف فایل از شاخه تلاش می‌کند اما blob ممکن است در تاریخچه باقی بماند. دسترسی پیوندها به خصوصی‌بودن مخزن وابسته است؛ آن را عمومی نکنید.
- Worker درخواست JSON احراز هویت‌شده را می‌پذیرد، اندازهٔ payload را محدود می‌کند و متن گزارش یا Secretها را log نمی‌کند. پاسخ سلامت نیز کلیدها یا جزئیات مخزن را افشا نمی‌کند.
- اگر رله در دسترس نباشد، فرایند گزارش برنامه می‌تواند خطای ارسال نشان دهد؛ در صورت وجود، از گزینهٔ تلاش مجدد استفاده کنید. خطای workflow انتشار یک مانع پیکربندی است و به معنی ارسال گزارش کاربر نیست.
- **`configured: false` در GET `/health`:** متغیر Worker و هر دو Secret رمزگذاری‌شده را بررسی و سپس Worker را دوباره مستقر/راه‌اندازی کنید.
- **شکست پیش‌آزمایی انتشار:** آدرس صحیح HTTPS، یکسان‌بودن دقیق کلیدهای دو سمت، استقرار آخرین نسخهٔ Worker و پشتیبانی از `POST /health` را بررسی کنید.
- **ثبت Issue ناموفق است:** وجود و خصوصی‌بودن مخزن، املای دقیق `OWNER/REPO`، انقضانداشتن توکن و مجوزهای **Issues: Read and write** و **Contents: Read and write** را بررسی کنید. در Cloudflare logs فقط وضعیت پالایش‌شده و request ID را ببینید؛ متن گزارش یا Secret را log یا ارسال نکنید.
- **Secretهای محیط production تنظیم نشده‌اند:** مراحل Cloudflare و GitHub Actions بالا را انجام دهید. مقدار Secretها را در این سند یا مخزن Git ننویسید.
