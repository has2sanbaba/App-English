# راهنمای امضای دیجیتال و انتشار نسخه رسمی (Release) — جوانه‌زبان

انتشار عمومی **جوانه‌زبان (PetalSpeak Kids)** منحصراً از طریق **GitHub Releases** و توسط پایپ‌لاین خودکار `.github/workflows/android-release.yml` انجام می‌شود (بدون انتشار در Google Play یا App Store).

> **سیاست امنیتی انتشار**: هیچ فایل Keystore، رمز عبور یا گواهی خصوصی هرگز نباید در مخزن Git ذخیره شود. همچنین پایپ‌لاین انتشار از ساخت و انتشار Release رسمیِ بدون امضای معتبر جلوگیری می‌کند.

## گام ۱: ساخت Keystore پایدار انتشار (فقط یک‌بار روی سیستم امن نگهدارنده)
روی رایانه شخصی و امن خود، دستور زیر را اجرا کنید و فایل `.jks` و رمزهای آن را در یک مدیر رمز عبور امن (Password Manager) ذخیره کنید:

```bash
keytool -genkeypair -v \
  -keystore petalspeak-release.jks \
  -alias petalspeak-release \
  -keyalg RSA -keysize 4096 \
  -validity 10000
```

سپس فایل Keystore را به رشته Base64 تک‌خطی تبدیل کنید:
```bash
base64 -w 0 petalspeak-release.jks > keystore.b64
```
*(در macOS از `base64 -i petalspeak-release.jks | tr -d '\n'` استفاده کنید و پس از ثبت در GitHub فایل موقت `keystore.b64` را حذف نمایید.)*

## گام ۲: تنظیم ۴ Secret در GitHub Repository
در مخزن `has2sanbaba/App-English` به مسیر زیر بروید:
**Settings → Secrets and variables → Actions → New repository secret**

و دقیقاً این ۴ مورد را ثبت کنید:

| نام Secret | مقدار |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | محتوای Base64 فایل `petalspeak-release.jks` |
| `RELEASE_KEYSTORE_PASSWORD` | رمز عبور فایل Keystore |
| `RELEASE_KEY_ALIAS` | نام Alias کلید (مثلاً `petalspeak-release`) |
| `RELEASE_KEY_PASSWORD` | رمز عبور کلید خصوصی |

## گام ۳: انتشار نسخه رسمی امضاشده
پس از ثبت ۴ Secret بالا، یکی از این دو کار را انجام دهید:
1. ثبت و Push یک تگ معنایی (Semantic Tag):
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
2. یا اجرای دستی ورک‌فلو از تب **Actions → Android Release — Signed APK & GitHub Release → Run workflow** و وارد کردن تگ (مثلاً `v1.0.0`).

## پایپ‌لاین انتشار چه کارهایی انجام می‌دهد؟
1. وجود هر ۴ Secret امضا را بررسی می‌کند (در صورت نبود، از انتشار نسخه نامعتبر جلوگیری می‌کند).
2. محتوای درسی را اعتبارسنجی و ۱۸۰ فایل تلفظ آفلاین انگلیسی آمریکایی را بسته‌بندی می‌کند.
3. تمام تست‌های خودکار و `lintRelease` را اجرا می‌کند.
4. APKهای Release بهینه‌شده با R8 (هم نسخه **Universal** و هم **ABI Splits** برای `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`) را امضا می‌کند.
5. امضای تمام APKها را با ابزار رسمی `apksigner verify` تأیید می‌کند.
6. فایل `SHA256SUMS.txt` و گواهی اصالت ساخت (`attest-build-provenance`) تولید کرده و **GitHub Release** عمومی را منتشر می‌کند.
