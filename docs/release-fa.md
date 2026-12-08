# راهنمای امضای دیجیتال و انتشار نسخه رسمی (Release) — زبانینو

انتشار عمومی **زبانینو (Zabanino)** منحصراً از طریق **GitHub Releases** و توسط پایپ‌لاین خودکار `.github/workflows/android-release.yml` انجام می‌شود (بدون انتشار در Google Play یا App Store).

> **سیاست امنیتی انتشار**: هیچ فایل Keystore، رمز عبور یا گواهی خصوصی هرگز نباید در مخزن Git ذخیره شود. همچنین پایپ‌لاین انتشار از ساخت و انتشار Release رسمیِ بدون امضای معتبر جلوگیری می‌کند.

## گام ۱: ساخت Keystore پایدار انتشار (فقط یک‌بار روی سیستم امن نگهدارنده)
روی رایانه شخصی و امن خود، دستور زیر را اجرا کنید و فایل `.jks` و رمزهای آن را در یک مدیر رمز عبور امن (Password Manager) ذخیره کنید:

```bash
keytool -genkeypair -v \
  -keystore zabanino-release.jks \
  -alias zabanino-release \
  -keyalg RSA -keysize 4096 \
  -validity 10000
```

سپس فایل Keystore را به رشته Base64 تک‌خطی تبدیل کنید:
```bash
base64 -w 0 zabanino-release.jks > keystore.b64
```
*(در macOS از `base64 -i zabanino-release.jks | tr -d '\n'` استفاده کنید و پس از ثبت در GitHub فایل موقت `keystore.b64` را حذف نمایید.)*

## گام ۲: تنظیم ۴ Secret در GitHub Repository
در مخزن `has2sanbaba/App-English` به مسیر زیر بروید:
**Settings → Secrets and variables → Actions → New repository secret**

و دقیقاً این ۴ مورد را ثبت کنید:

| نام Secret | مقدار |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | محتوای Base64 فایل `zabanino-release.jks` |
| `RELEASE_KEYSTORE_PASSWORD` | رمز عبور فایل Keystore |
| `RELEASE_KEY_ALIAS` | نام Alias کلید (مثلاً `zabanino-release`) |
| `RELEASE_KEY_PASSWORD` | رمز عبور کلید خصوصی |

## گام ۳: انتشار نسخه رسمی امضاشده
پس از ثبت ۴ Secret بالا، یکی از این دو کار را انجام دهید:
1. ثبت و Push یک تگ معنایی (Semantic Tag):
   ```bash
   git tag v3.1.0
   git push origin v3.1.0
   ```
2. یا اجرای دستی ورک‌فلو از تب **Actions → Android Release — Signed APK & GitHub Release → Run workflow** و وارد کردن تگ دقیقاً مطابق `versionName` در `app/build.gradle.kts` (پیش‌فرض فعلی `v3.1.0` است).

اجرای مجدد با تگ موجود مجاز است: workflow همان Release را با APKهای تازه و توضیحات متناظر از `CHANGELOG.fa.md` به‌روزرسانی و assetهای هم‌نام را جایگزین می‌کند. در اجرای دستی، پس از انتشار موفق، همان تگ به commit همین build منتقل می‌شود؛ در نتیجه پیوندهای خودکار GitHub برای **Source code (zip)** و **Source code (tar.gz)** نیز از سورس همین build ساخته می‌شوند. این کار عمداً ref تگ نسخه را به‌روزرسانی می‌کند، اما نام و شمارهٔ نسخه را تغییر نمی‌دهد. تگ باید با نسخهٔ فعلی برنامه برابر باشد؛ این بررسی مانع اجرای دوباره روی همان تگ نمی‌شود.

فایل ZIP جداگانه‌ای از APKها ساخته یا به Release اضافه نمی‌شود. GitHub خودش آرشیوهای سورس ZIP و tar.gz را از تگ ارائه می‌کند.

**برای نسخهٔ جدید:** `versionName` و `versionCode` را افزایش دهید، یک بخش همان نسخه به ابتدای `CHANGELOG.fa.md` اضافه کنید، سپس تگ متناظر را وارد کنید. نسخهٔ جاری `3.1.0` و `versionCode` برابر `4` است.

## پایپ‌لاین انتشار چه کارهایی انجام می‌دهد؟
1. وجود هر ۴ Secret امضا را بررسی می‌کند (در صورت نبود، از انتشار نسخه نامعتبر جلوگیری می‌کند).
2. محتوای درسی را اعتبارسنجی و ۵۴۴ فایل گفتاری آفلاین انگلیسی آمریکایی را بسته‌بندی می‌کند.
3. تمام تست‌های خودکار و `lintRelease` را اجرا می‌کند.
4. APKهای Release بهینه‌شده با R8 (هم نسخه **Universal** و هم **ABI Splits** برای `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`) را امضا می‌کند.
5. امضای تمام APKها را با ابزار رسمی `apksigner verify` تأیید می‌کند.
6. فایل `SHA256SUMS.txt` و متن توضیحات نسخه از بخش هم‌نام `CHANGELOG.fa.md` را تولید می‌کند؛ ZIP اختصاصی APKها ساخته نمی‌شود.
7. گواهی اصالت ساخت (`attest-build-provenance`) را تولید و **GitHub Release** عمومی را منتشر/به‌روزرسانی می‌کند. GitHub آرشیوهای سورس ZIP و tar.gz را خودکار از تگ می‌سازد و اجرای دستی مجدد تگ را به commit همین build منتقل می‌کند.
