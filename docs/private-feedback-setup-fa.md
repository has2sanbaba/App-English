# راهنمای راه‌اندازی سیستم دریافت خصوصی گزارش خطا و پیشنهادها (زبانینو)

برای اینکه گزارش‌های کاربران **کاملاً خصوصی** باشند و هیچ کاربر دیگری روی مخزن عمومی `has2sanbaba/App-English` نتواند آن‌ها را ببیند — و همچنین **هیچ توکن گیت‌هابی داخل فایل APK قرار نگیرد** — زبانینو از یک رله سرورلس رایگان (Cloudflare Worker) استفاده می‌کند.

## مراحل راه‌اندازی در کمتر از ۳ دقیقه

1. **ساخت مخزن خصوصی (Private Repository) در گیت‌هاب:**
   - در حساب GitHub خود یک مخزن **Private** جدید بسازید؛ مثلاً `has2sanbaba/zabanino-private-feedback`.
2. **ساخت Fine-Grained Personal Access Token:**
   - از `GitHub → Settings → Developer settings → Personal access tokens → Fine-grained tokens` یک توکن جدید بسازید.
   - دسترسی را **فقط** به مخزن خصوصی `zabanino-private-feedback` و فقط مجوز **`Issues: Read and write`** محدود کنید.
3. **استقرار رایگان Worker در Cloudflare:**
   ```bash
   cd backend/feedback-relay
   npx wrangler login
   npx wrangler secret put GITHUB_TOKEN      # توکن مرحله ۲ را وارد کنید
   npx wrangler secret put APP_INTAKE_KEY    # یک کلید تصادفی کوتاه برای جلوگیری از اسپم
   npx wrangler deploy
   ```
   پس از دیپلوی، آدرسی شبیه `https://zabanino-private-feedback-relay.<your-subdomain>.workers.dev` دریافت می‌کنید.
4. **اتصال خودکار در بیلد انتشار (GitHub Release Secrets):**
   - در تنظیمات مخزن `has2sanbaba/App-English → Settings → Secrets and variables → Actions`:
     - `ZABANINO_FEEDBACK_ENDPOINT_URL` = آدرس HTTPS ورکر شما
     - `ZABANINO_FEEDBACK_APP_KEY` = کلید `APP_INTAKE_KEY` مرحله ۳
   - از بیلد بعدی، هر گزارش خطا یا پیشنهادی که والدین در داخل برنامه ثبت کنند، مستقیم و محرمانه به‌عنوان یک **Private Issue** در مخزن خصوصی شما ایجاد می‌شود!
