# 📡 قرارداد کامل API — Learnian

> این سند **از روی کد کلاینت** نوشته شده است و منبع حقیقت همان DTOهای `@Serializable` است:
> `features/review/.../data/dto/WordDetailDto.kt`، `features/quiz/.../data/dto/QuizSessionDto.kt`،
> `features/stats/.../data/dto/StatsDashboardDto.kt`، `features/learning/.../data/dto/LearningDtos.kt`،
> `features/home/.../data/dto/HomeDashboardDto.kt`، `features/splash/.../data/dto/SplashConfigDto.kt` و
> `features/auth/.../session/SessionRefresher.kt` (قرارداد refresh). با هر تغییر در DTOها این سند باید هم‌زمان تغییر کند.

---

## ۱. قواعد عمومی (مشترک همه‌ی درخواست‌ها)

| مورد | مقدار در کلاینت |
| --- | --- |
| Base URL (پیش‌فرض = TEST) | `https://api-test.learnian.com/api/` |
| Base URL (FINAL) | `https://api.learnian.com/api/` |
| تنظیم محیط | `AppConfig.environment` (پیش‌فرض `TEST`) |
| قالب داده | JSON با نام‌گذاری **snake_case** در همه‌ی endpointها (از جمله `auth/refresh`؛ بخش ۳.۱۰) |
| `Content-Type` | `application/json` فقط روی درخواست‌های دارای بدنه |
| احراز هویت | هدر `Authorization: Bearer <access_token>` به‌صورت خودکار روی همه‌ی درخواست‌ها (اگر توکن ذخیره شده باشد) |
| زبان و متادیتا | هدرهای `Accept-Language` (مطابق زبان انتخاب‌شده در اپ)، `X-Platform`، `X-App-Version`، `X-App-Build`، `X-Device-Model` و کش شرطی `If-None-Match` (`304 Not Modified`) |
| پیام‌های خطای JSON | فیلدهای ناشناخته نادیده گرفته می‌شوند (`ignoreUnknownKeys = true`) |
| فیلدهای null | هم `null` و هم حذف کامل فیلد مجاز است (تقریباً همه‌ی فیلدهای پاسخ مقدار پیش‌فرض دارند؛ استثناها در بخش ۱.۲) |
| Envelope | **ندارد**؛ بدنه‌ی پاسخ مستقیماً همان مدل است |
| Timeout کلاینت | `10_000ms` (`AppConfig.API_TIMEOUT_MS`) برای هر درخواست (Review, Quiz, Stats, Learning)؛ سقف اضطراری Ktor ‏`HttpTimeout` ‏(30s) |
| صفحه‌بندی | ندارد؛ همه‌ی لیست‌ها snapshot کامل‌اند |
| کدهای وضعیت | هر status غیر از `2xx` در کلاینت به خطا تبدیل می‌شود (بدنه‌ی خطا خوانده نمی‌شود) |

### ۱.۱ نکات حیاتی برای تیم بک‌اند

1. **بودجه‌ی زمانی ۱۰ ثانیه:** کلاینت روی هر درخواست تا `10_000ms` صبر می‌کند (`AppConfig.API_TIMEOUT_MS` + سقف اضطراری Ktor ‏`HttpTimeout`). سرور فقط باید از بخش عمده‌ی این بودجه فاصله داشته باشد (هدف: پاسخ زیر ~۲ ثانیه برای UX جادویی و زیر ۱۰ ثانیه به‌صورت سخت‌گیرانه)؛ اما timeout واقعی همچنان ممکن است در صورت خرابی شبکه/سرور رخ بدهد، در آن صورت کلاینت خطا را به داده‌ی محلی (bundled catalog) تبدیل می‌کند تا صفحه‌ها هرگز خالی نمانند. این fallback برای حالت آفلاینِ واقعی by-design است، نه رفتار پنهان دائمی.
2. **بدنه‌ی خالی برای endpointهای نوشتن مجاز است:** کلاینت برای همه‌ی عملیات نوشتن (`postUnit`/`putUnit`/`deleteUnit`) هر status در بازه‌ی 2xx — چه `200` با بدنه‌ی JSON چه `204 No Content` — را موفق می‌داند و بدنه را اصلاً نمی‌خواند (`KtorClientWrapper`). ذخیره‌ی Learning وقتی موفق است که پاسخ 2xx باشد؛ دیگر به‌خاطر `{ "success": true }` نبودن «ذخیره نشد» نشان داده نمی‌شود.
3. **قرارداد پیشنهادی خطا:** `{ "message": "پیام قابل نمایش", "code": "VALIDATION_ERROR" }` با status مناسب (`400`, `401`, `404`, `409`, `429`). کلاینت فعلاً متن `message` را نمایش نمی‌دهد، اما برای دیباگ و نسخه‌های بعدی لازم است.
4. **احراز هویت و ۴۰۱:** روی پاسخ `401`، کلاینت یک‌بار `POST auth/refresh` را صدا می‌زند، توکن را جایگزین می‌کند و همان درخواست را تکرار می‌کند. اگر refresh شکست بخورد، توکن پاک می‌شود و رویداد `SessionExpired` منتشر می‌شود؛ `App()` با `SessionExpiryEffect` آن را می‌گیرد، استک را به قیف ورود ریست می‌کند و پیام «نشست شما منقضی شد» را نشان می‌دهد. پس از سمت سرور فقط لازم است `401` درست برگردانده شود.
5. **نام‌گذاری: همه‌چیز snake_case است** — از جمله `auth/refresh` (`access_token`، `refresh_token`، `token_type`، `expires_in`). DTOها در کلاینت با `@SerialName` snake_case هستند (`RefreshTokenDto` در `features/auth/.../dto/AuthDto.kt`)، پس سرور برای هیچ endpointی camelCase نگیرد.
6. **شناسه‌ها opaque هستند:** هر شناسه‌ای که سرور می‌دهد باید همان‌طور برگردانده شود. شناسهٔ عمومی واژه UUID است (مثل `0195f2f0-7c1a-7d3e-9a10-2f6b8c4d5e60`). شناسه‌های نمونه‌ای مثل `word_abandon_1` فقط placeholder طراحی بودند و در پایگاه داده وجود ندارند.

### ۱.۲ استثناهای «اجباری»

| DTO | فیلد اجباری | نتیجه‌ی نبودنش |
| --- | --- | --- |
| `PackageDto` (کاتالوگ آموزش) | `id` | خطای deserialization → کل کاتالوگ دور ریخته می‌شود و اپ روی داده‌ی محلی می‌ماند |
| `EnrollmentDto` | `package_id` | همان: کل کاتالوگ دور ریخته می‌شود |
| `QuizQuestionDto` | `word` و (برای انواع انتخابی) `correct_option_id` | فقط همان سؤال حذف می‌شود |
| `QuizOptionDto` | `text` | فقط همان گزینه حذف می‌شود |
| سایر DTOها | — | همه فیلدها پیش‌فرض دارند و نبودشان خطا نمی‌دهد |

---

## ۲. جدول کل اندپوینت‌ها

وضعیت‌ها: ✅ در کد پیاده‌شده و در DI وصل است · 🟡 کد آماده است ولی DI فعلاً نسخه‌ی دمو را صدا می‌زند · ⛔️ در کلاینت وجود ندارد (قرارداد پیشنهادی برای ساخت)

| # | Method | Path (نسبت به `/api/`) | Auth | وضعیت | مصرف‌کننده در اپ |
| --- | --- | --- | --- | --- | --- |
| ۱ | `GET` | `words?word={wordId}` | بله | ✅ | `ReviewApi` → صفحه‌ی مرور کلمه و جزئیات کلمه |
| ۲ | `POST` | `words/{wordId}/reviews` | بله | ✅ | `ReviewApi` → ثبت امتیاز FSRS (Again/Hard/Good/Easy) |
| ۳ | `POST` | `words/{wordId}/bookmark` | بله | ✅ | `ReviewApi` → افزودن/حذف بوکمارک |
| ۴ | `GET` | `quiz/session` | بله | ✅ | `QuizApi` → یک راند آزمون (۵ نوع سؤال) |
| ۵ | `POST` | `quiz/answers` | بله | ✅ | `QuizApi` → گزارش نتیجه‌ی هر سؤال |
| ۵b | `POST` | `quiz/complete` | بله | ✅ | `QuizApi` → ثبت پایان راند آزمون و دریافت امتیاز لورن (Lurn) |
| ۶ | `GET` | `stats/dashboard` | بله | ✅ | `StatsApi` → کل تب آمار (شامل فعالیت روزانه و آزمون‌های روزانه) |
| ۷ | `GET` | `learning/catalog` | بله | ✅ | `LearningRemoteApi` → هاب آموزش، پیشرفت واقعی بسته‌ها، دسته‌بندی و سطوح چندگانه CEFR |
| ۸ | `PUT` | `learning/packages/{packageId}/plan` | بله | ✅ | `LearningRemoteApi` → ذخیره‌ی تنظیمات مطالعه |
| ۹ | `DELETE` | `learning/packages/{packageId}/plan` | بله | ✅ | `LearningRemoteApi` → غیرفعال کردن بسته |
| ۹b | `POST` | `learning/packages/{packageId}/plan/reset` | بله | ✅ | `LearningRemoteApi` → بازگردانی سهمیه روزانه بسته به پیش‌فرض (۱۰ واژه) |
| ۱۰ | `POST` | `auth/refresh` | خیر | ✅ | `SessionRefresher` → تازه‌سازی توکن |
| ۱۱ | `GET` | `home/dashboard` | بله | ✅ | `HomeRemoteApi` → کل تب خانه (شامل پیام خوشامد پویا و موجودی لورن) |
| ۱۲ | `GET` | `users/me` | بله | ✅ | `ProfileRemoteApi` → پروفایل، سطح و پلن فعال |
| ۱۳ | `PATCH` | `profile/me` | بله | ✅ | `ProfileRemoteApi` → ویرایش نام، نام کاربری، بیو و سطح |
| ۱۴ | `GET` | `billing/me/referral` | بله | ✅ | `ProfileRemoteApi` → کد معرف و آمار پاداش کاربر |
| ۱۵ | `POST` | `billing/discounts/redeem` | بله | ✅ | `ProfileRemoteApi` → اعمال کد تخفیف |
| ۱۶ | `POST` | `billing/referrals/apply` | بله | ✅ | `ProfileRemoteApi` → ثبت کد معرف دوست |
| ۱۷ | `GET` | `platform/version-check` | خیر | ✅ | `AppVersionApi` → بررسی وضعیت نسخه (به‌روز / آپدیت اختیاری / منسوخ) |

⚠️ شماره‌های ۷ تا ۹ کد کامل دارند (`LearningRemoteApi`) اما `LearningModule.kt` فعلاً `DemoLearningApi` را bind می‌کند؛ با یک خط تغییر فعال می‌شوند.

### ۲.۱ اندپوینت‌های لازم که هنوز در کلاینت وجود ندارند

این‌ها امروز با داده‌ی فیک/محلی کار می‌کنند و برای نسخه‌ی واقعی باید ساخته شوند (جزئیات در بخش ۴):

| Method | Path پیشنهادی | جایگزین چه چیزی می‌شود |
| --- | --- | --- |
| `POST` | `auth/otp/send` | `AuthRepositoryImpl.sendOtp` (تأخیر ساختگی ۶۰۰ms) |
| `POST` | `auth/otp/verify` | `AuthRepositoryImpl.verifyOtp` (توکن mock) |
| `POST` | `auth/password/verify` | `AuthRepositoryImpl.verifyPassword` (توکن mock) |
| `POST` | `auth/logout` | دکمه‌ی خروج پروفایل (فعلاً no-op) |
| `GET` | `config/app` | `SplashRepositoryImpl` (نسخه و maintenance هاردکد) |
| `GET` | `learning/words` | کتابخانه‌ی کلمات واقعی کاربر (پیاده‌شده در `ReviewApi`) |

---

## ۳. جزئیات اندپوینت‌های پیاده‌شده

### ۳.۱ `GET words?word={wordId}` — جزئیات کامل یک کلمه

| مورد | مقدار |
| --- | --- |
| مسیر کامل | `https://api-test.learnian.com/api/words?word={wordId}` |
| Query param | `word` — الزامی؛ شناسهٔ عمومی واژه (UUID ذخیره‌شده). مثال: `0195f2f0-7c1a-7d3e-9a10-2f6b8c4d5e60` |
| Path param | ندارد |
| هدرها | `Authorization: Bearer ...` (خودکار) |
| پاسخ موفق | `200` + شیء `WordDetail` (زیر) |
| خطاهای مهم | `404` کلمه پیدا نشد؛ `422` فقط وقتی پارامتر `word` غایب یا خالی است |

کلاینت تمام فیلدها را اختیاری می‌بیند و برای هر فیلد غایب مقدار خالی می‌گذارد؛ اما برای اینکه صفحه‌ی مرور کامل باشد این‌ها را بفرستید:

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `word_id` | string | اگر خالی باشد کلاینت همان مقدار پارامتر `word` را می‌گذارد |
| `word` | string | کلمه‌ی انگلیسی (تیتر صفحه) |
| `phonetic` | string | مثل `/əˈbændən/` |
| `level` | string | مثل `B2/C1` |
| `lesson` | string | مثل `درس ۲` |
| `parts_of_speech` | string[] | مثل `["Verb", "Noun"]` |
| `primary_part_of_speech_fa` | string | برچسب فارسی، مثل `فعل` |
| `primary_part_of_speech_en` | string | مثل `Verb` |
| `persian_meanings` | string[] | چند معنی فارسی، به ترتیب اهمیت |
| `persian_explanation` | string | توضیح فارسی |
| `simple_english_definition` | string | تعریف ساده‌ی انگلیسی |

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `context_sentence` | object | `{ english_text, highlighted_word, persian_text, audio_url? }` — `highlighted_word` باید زیررشته‌ی `english_text` باشد تا هایلایت شود |
| `synonyms` | string[] | مترادف‌ها |
| `antonyms` | string[] | متضادها |
| `mnemonic` | object | `{ title, story, hook_fa, highlighted_hook, coding_tag, illustration_url? }` — `highlighted_hook` زیررشته‌ی `hook_fa` |
| `etymology` | object | `{ root_origin, root_term, root_meaning, derivatives[] }` و هر derivative: `{ title, english_term, part_of_speech, persian_meaning, example_phrase? }` |
| `collocations` | object[] | `{ english_phrase, persian_meaning, icon_key }` — `icon_key` ∈ `ship` \| `sad` \| `cancel` \| هر مقدار دیگر (آیکون پیش‌فرض link) |
| `real_examples` | object[] | `{ english_text, highlighted_word, persian_text }` |
| `review_progress` | object | `{ current_index, total_count, streak_days, coach_tip }` — `current_index` همان عددی است که در هدر «X / Y» دیده می‌شود و مبنای نوار پیشرفت است (1-based توصیه می‌شود)؛ `coach_tip` متن فارسیِ بنر مربی |
| `fsrs_intervals` | object | `{ again_text, hard_text, good_text, easy_text }` — **متن آماده‌ی نمایش** زیر هر دکمه (مثل `۱ دقیقه`، `۲ روز`) و باید توسط سرور لوکالایز شود |
| `is_bookmarked` | boolean | وضعیت بوکمارک کاربر |

نمونه‌ی پاسخ:

```json
{
  "word_id": "word_abandon_1",
  "word": "Abandon",
  "phonetic": "/əˈbændən/",
  "level": "B2/C1",
  "lesson": "درس ۲",
  "parts_of_speech": ["Verb", "Noun"],
  "primary_part_of_speech_fa": "فعل",
  "primary_part_of_speech_en": "Verb",
  "persian_meanings": ["رها کردن", "ترک کردن", "واگذار کردن"],
  "persian_explanation": "دست برداشتن عمدی و همیشگی از یک چیز یا یک شخص.",
  "simple_english_definition": "To leave a place, thing, or person, usually forever.",
  "context_sentence": {
    "english_text": "They had to abandon the car in the snow.",
    "highlighted_word": "abandon",
    "persian_text": "مجبور شدند ماشین را در برف رها کنند.",
    "audio_url": "https://cdn.learnian.com/audio/abandon_sentence.mp3"
  },
  "synonyms": ["leave", "desert", "forsake"],
  "antonyms": ["keep", "retain"],
  "mnemonic": {
    "title": "یادسپاری با تصویر",
    "story": "یک کشتی را در دریا رها می‌کنی...",
    "hook_fa": "a + band + on → باند را رها کن و برو",
    "highlighted_hook": "رها کن",
    "coding_tag": "ABANDON = A BAND ON",
    "illustration_url": "https://cdn.learnian.com/mnemonic/abandon.png"
  },
  "etymology": {
    "root_origin": "فرانسوی قدیم",
    "root_term": "a bandon",
    "root_meaning": "تحت کنترل / به اختیار",
    "derivatives": [
      { "title": "abandonment", "english_term": "abandonment", "part_of_speech": "Noun", "persian_meaning": "رهاسازی", "example_phrase": "child abandonment" }
    ]
  },
  "collocations": [
    { "english_phrase": "abandon ship", "persian_meaning": "کشتی را ترک کردن", "icon_key": "ship" }
  ],
  "real_examples": [
    { "english_text": "He abandoned his plan.", "highlighted_word": "abandoned", "persian_text": "او نقشه‌اش را رها کرد." }
  ],
  "review_progress": { "current_index": 3, "total_count": 20, "streak_days": 12, "coach_tip": "امروز عالی پیش می‌روی!" },
  "fsrs_intervals": { "again_text": "۱ دقیقه", "hard_text": "۶ دقیقه", "good_text": "۲ روز", "easy_text": "۷ روز" },
  "is_bookmarked": false
}
```

### ۳.۲ `POST words/{wordId}/reviews` — ثبت امتیاز FSRS

| مورد | مقدار |
| --- | --- |
| Path param | `wordId` |
| بدنه | `{ "rating": 3 }` |
| پاسخ موفق | هر status در بازه‌ی 2xx (با بدنه یا `204` خالی؛ کلاینت بدنه را نمی‌خواند) |

معنی `rating` (کلاینت دقیقاً همین چهار مقدار را می‌فرستد):

| مقدار | معنی | دکمه در UI |
| --- | --- | --- |
| `1` | Again / فراموش کردم | دکمه‌ی قرمز |
| `2` | Hard / سخت بود | دکمه‌ی کهربایی |
| `3` | Good / خوب بود | دکمه‌ی سبز |
| `4` | Easy / آسان بود | دکمه‌ی آبی |

نکته: نتیجه‌ی این درخواست در UI بلوکه نمی‌شود (best-effort)؛ اما درست همین است که وضعیت FSRS و `review_progress.current_index` را در سرور جلو ببرد، چون کلاینت هیچ‌وقت ایندکس را خودش تغییر نمی‌دهد و همیشه آن را از پاسخ `GET words?word={wordId}` می‌خواند.

### ۳.۳ `POST words/{wordId}/bookmark` — ذخیره/حذف بوکمارک

| مورد | مقدار |
| --- | --- |
| بدنه | `{ "bookmarked": true }` (وضعیت نهایی، نه toggle) |
| پاسخ موفق | هر status در بازه‌ی 2xx (با بدنه یا `204` خالی؛ کلاینت بدنه را نمی‌خواند) |

نکته: این endpoint باید **idempotent** باشد (همان مقدار تکراری = همان نتیجه). کلاینت وضعیت را خوش‌بینانه روی UI اعمال می‌کند و بعد این درخواست را می‌فرستد؛ اگر شکست بخورد، UI تا پایان عمر پروسه همان وضعیت را نگه می‌دارد.

### ۳.۴ `GET quiz/session` — یک راند آزمون

| مورد | مقدار |
| --- | --- |
| Query | ندارد |
| پاسخ موفق | `200` + شیء `QuizSession` |

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `session_id` | string | شناسه‌ی راند |
| `streak_days` | int | روزهای زنجیره (هدر) |
| `accuracy_percent` | int | درصد دقت ۰..۱۰۰ |
| `current_index` | int | شماره‌ی سؤال فعلی (نمایش «X / Y») |
| `total_count` | int | تعداد کل سؤال‌ها؛ اگر نیاید = تعداد `questions` |
| `questions` | object[] | لیست سؤال‌ها |

هر سؤال (همه‌ی انواع یک شیء مشترک دارند و فقط `type` تفاوت را می‌سازد):

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `id` | string | شناسه‌ی سؤال؛ اگر نیاید کلاینت `question_<word>` می‌سازد. همان مقدار در `quiz/answers` برمی‌گردد |
| `type` | string | یکی از: `en_to_fa`، `fa_to_en`، `listening`، `sentence_blank`، `spelling` |
| `prompt` | string? | متن دستور سؤال؛ اگر نیاید متن ترجمه‌شده‌ی اپ استفاده می‌شود |
| `word` | string | **برای همه‌ی انواع اجباری است**؛ سؤال بدون آن دور ریخته می‌شود |
| `phonetic` | string | تلفظ |
| `level` | string | سطح |
| `part_of_speech` | string | نقش دستوری |
| `meaning` | string | معنی فارسی |
| `definition` | string | تعریف انگلیسی |
| `context_sentence` | string | جمله‌ی نمونه |
| `context_translation` | string | ترجمه‌ی جمله |
| `mnemonic` | string | یادسپاری |
| `etymology` | string | ریشه‌شناسی |
| `ai_hint` | string | راهنمای هوشمند |
| `options` | object[] | `{ id, text, phonetic?, meaning?, tag? }`؛ `id` و `text` هر دو لازم‌اند (گزینه‌ی بی‌متن حذف می‌شود) |
| `correct_option_id` | string | **باید دقیقاً یکی از `options[].id` باشد**؛ برای انواع انتخابی اجباری است |
| `audio_url` | string? | برای `listening` |
| `accent` | string | برای `listening`، پیش‌فرض `US` |
| `sentence` | string | برای `sentence_blank` (جمله با جای خالی) |
| `sentence_translation` | string | برای `sentence_blank` |
| `revealed_indices` | int[] | برای `spelling`: ایندکس حروفی که از قبل نمایش داده می‌شوند (۰-based، داخل طول `word`) |
| `letter_bank` | string[] | برای `spelling` **اجباری**؛ اگر خالی باشد سؤال دور ریخته می‌شود |
| `hint` | string | راهنمای `spelling` |

الزامات به تفکیک نوع:

| type | فیلدهای الزامی |
| --- | --- |
| `en_to_fa` / `fa_to_en` | `word`، `options` (حداقل ۲)، `correct_option_id` |
| `listening` | `word`، `options`، `correct_option_id`، `audio_url` (توصیه‌شده) |
| `sentence_blank` | `word`، `options`، `correct_option_id`، `sentence` |
| `spelling` | `word` (= پاسخ صحیح)، `letter_bank` |

نمونه:

```json
{
  "session_id": "quiz_2024_11_27",
  "streak_days": 12,
  "accuracy_percent": 78,
  "current_index": 2,
  "total_count": 10,
  "questions": [
    {
      "id": "q_abandon_meaning",
      "type": "en_to_fa",
      "word": "Abandon",
      "phonetic": "/əˈbændən/",
      "level": "B2",
      "part_of_speech": "Verb",
      "meaning": "رها کردن",
      "definition": "to leave something behind",
      "context_sentence": "They had to abandon the car.",
      "context_translation": "مجبور شدند ماشین را رها کنند.",
      "options": [
        { "id": "opt_1", "text": "رها کردن" },
        { "id": "opt_2", "text": "ساختن" },
        { "id": "opt_3", "text": "خریدن" },
        { "id": "opt_4", "text": "بخار شدن" }
      ],
      "correct_option_id": "opt_1"
    },
    {
      "id": "q_abandon_spell",
      "type": "spelling",
      "word": "Abandon",
      "meaning": "رها کردن",
      "revealed_indices": [0],
      "letter_bank": ["b", "n", "d", "o", "a", "n", "a"],
      "hint": "حرف اول نمایش داده شده است"
    }
  ]
}
```

### ۳.۵ `POST quiz/answers` — گزارش نتیجه‌ی هر سؤال

| مورد | مقدار |
| --- | --- |
| بدنه | `{ "question_id": "q_abandon_meaning", "is_correct": true }` |
| پاسخ موفق | هر status در بازه‌ی 2xx (با بدنه یا `204` خالی؛ کلاینت بدنه را نمی‌خواند) |

نکته: `question_id` همان `id`ی است که در `GET quiz/session` آمده (یا fallbackی که کلاینت ساخته). ارسال تکراری باید بی‌خطر باشد؛ کلاینت نتیجه را از سمت خودش هم محاسبه می‌کند و این درخواست best-effort است.

---

### ۳.۶ `GET stats/dashboard` — کل تب آمار

| مورد | مقدار |
| --- | --- |
| Query | ندارد |
| پاسخ موفق | `200` + شیء `StatsDashboard` |

همه‌ی مقادیر اندازه‌گیری‌شده از سمت سرور هستند (`docs/api/dashboard-v1.md`) و دیگر کاتالوگ استاتیک وجود ندارد. مقادیر اندازه‌گیری‌نشده (`null`) در UI به‌صورت «—» یا «هنوز اندازه‌گیری نشده» نمایش داده می‌شوند.

| بخش | فیلدها |
| --- | --- |
| `memory` | `studied_words` (int)، `promoted_this_week` (int) |
| `vocabulary` | `total_words`، `added_this_week`، `mastered_words`، `mastered_percent` (`int?`، ۰..۱۰۰) |
| `accuracy` | `answered` (int)، `correct` (int)، `correct_percent` (`int?`، ۰..۱۰۰) |
| `streak` | `current_days`، `record_days` |
| `weekly_activity` | `total_reviews`، `total_words`، `total_quizzes`، `active_days`، `days[]` = `{ day, reviews, words_studied, quizzes, is_active }` (فیلدهای قدیمی `minutes` برای سازگاری حفظ شده‌اند ولی UI فقط تعداد کارکرد را نمایش می‌دهد) |
| `quiz` | `total_completed`، `completed_today`، `completed_this_week`، `points_earned` (آمار چالش آزمون روزانه از `point_ledger`) |
| `mastery` | `total_words`، `segments[]` = `{ key, label, count }`؛ `key` ∈ `new`\|`learning`\|`reviewing`\|`mastered` (درصد و ترتیب نمایش در کلاینت محاسبه می‌شود) |
| `stability` | `stability_days` (`float?`، روز)، `retrievability_percent` (`int?`، ۰..۱۰۰) |

نمونه:

```json
{
  "memory": { "studied_words": 128, "promoted_this_week": 9 },
  "vocabulary": { "total_words": 140, "added_this_week": 25, "mastered_words": 31, "mastered_percent": 22 },
  "accuracy": { "answered": 940, "correct": 811, "correct_percent": 86 },
  "streak": { "current_days": 4, "record_days": 11 },
  "weekly_activity": {
    "total_reviews": 210,
    "total_minutes": 74,
    "average_minutes": 12.3,
    "days": [
      { "day": "2026-03-04", "reviews": 20, "minutes": 9 }
    ]
  },
  "mastery": {
    "total_words": 140,
    "segments": [
      { "key": "new", "label": "جدید", "count": 12 },
      { "key": "learning", "label": "در حال یادگیری", "count": 30 },
      { "key": "reviewing", "label": "در مرور", "count": 67 },
      { "key": "mastered", "label": "تثبیت‌شده", "count": 31 }
    ]
  },
  "stability": { "stability_days": 12.4, "retrievability_percent": 91 }
}
```

### ۳.۷ `GET learning/catalog` — کاتالوگ بسته‌ها + ثبت‌نام‌های کاربر

| مورد | مقدار |
| --- | --- |
| Query | ندارد |
| پاسخ موفق | `200` + `{ packages[], enrollments[], study_capacity }` |

`packages[]` (همه‌ی فیلدها اختیاری‌اند جز `id`؛ اما برای UI کامل بفرستید):

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `id` | string | مثل `pkg_504_essential` |
| `title`, `description` | string | متن محتوا (فارسی/انگلیسی) |
| `category` | string | `general` \| `specialized` \| `exams` \| `migration` (هر مقدار دیگر = general) |
| `cefr_band` | string | سطح اصلی: `a1_a2` \| `b1` \| `b2` \| `c1_c2` |
| `cefr_bands` | string[] | تمام سطوحی که بسته پوشش می‌دهد (مثلاً `["a1_a2","b1","b2","c1_c2"]` برای بسته چندسطحی)؛ در کلاینت فیلتر سطوح CEFR روی این لیست کار می‌کند |
| `level_label` | string | برچسب محاسبه‌شده توسط سرور برای تک‌سطح (`B2`) یا بازه چندسطحی (`B1–B2`، `A1–C2`) |
| `version` | string | مثل `1.0` |
| `total_words`, `lesson_count` | int | |
| `audio_coverage` | int | درصد ۰..۱۰۰ |
| `fsrs_version` | string | مثل `FSRS v5` |
| `rating` | float | ۰..۵ |
| `rating_count`, `student_count` | int | |
| `recommended_daily_words` | int | پیش‌فرض ۲۰ (بازه‌ی مجاز ۵..۶۰) |
| `why_study` | string | متن «چرا این بسته؟» |
| `highlights` | string[] | بولت‌های مزیت |
| `testimonial` | object? | `{ quote, name, rank, badge, initials }` |

`enrollments[]` (تنظیمات مطالعه و پیشرفت کاربر روی هر بسته):

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `package_id` | string | اجباری؛ اگر به بسته‌ای اشاره کند که در `packages` نیست، نادیده گرفته می‌شود |
| `daily_quota` | int | ۵..۶۰ |
| `practice_mode` | string | `flashcards` \| `quiz` (هر مقدار دیگر = flashcards) |
| `is_active` | bool | |
| `learned_words`, `due_today`, `learned_today` | int | پیشرفت |

`study_capacity` (int): ظرفیت کل روزانه برای محاسبه‌ی درصد اشغال ظرفیت؛ پیش‌فرض ۴۰.

نمونه:

```json
{
  "packages": [
    {
      "id": "pkg_504_essential",
      "title": "۵۰۴ واژه‌ی ضروری",
      "description": "پایه‌ی واژگان انگلیسی برای مکالمه و آزمون",
      "category": "general",
      "cefr_band": "b1",
      "level_label": "B1 • متوسط",
      "audience_label": "برای همه",
      "updated_label": "به‌روزرسانی: آبان ۱۴۰۴",
      "version": "1.2",
      "total_words": 504,
      "lesson_count": 42,
      "audio_coverage": 92,
      "fsrs_version": "FSRS v5",
      "rating": 4.8,
      "rating_count": 1240,
      "student_count": 18400,
      "recommended_daily_words": 20,
      "why_study": "پرکاربردترین واژگان آزمون‌ها و مکالمه‌ی روزمره",
      "highlights": ["۵۰۴ واژه‌ی پرتکرار", "تمرین شنیداری", "مرور با FSRS"],
      "testimonial": { "quote": "بهترین بسته‌ای که تا حالا خوندم", "name": "سارا", "rank": "رتبه ۱۲", "badge": "IELTS 7.5", "initials": "س" }
    }
  ],
  "enrollments": [
    { "package_id": "pkg_504_essential", "daily_quota": 20, "practice_mode": "flashcards", "is_active": true, "learned_words": 320, "due_today": 18, "learned_today": 12 }
  ],
  "study_capacity": 40
}
```

### ۳.۸ `PUT learning/packages/{packageId}/plan` — ذخیره‌ی تنظیمات مطالعه

| مورد | مقدار |
| --- | --- |
| Path param | `packageId` مثل `pkg_504_essential` |
| بدنه | `{ "daily_quota": 25, "practice_mode": "quiz", "is_active": true }` |
| پاسخ موفق | هر status در بازه‌ی 2xx (با بدنه یا `204` خالی؛ کلاینت بدنه را نمی‌خواند) |

- `daily_quota` در کلاینت به بازه‌ی `5..60` clamp می‌شود؛ سرور هم همین را اعتبارسنجی کند (`400` بیرون از بازه).
- `practice_mode` فقط `flashcards` یا `quiz`.
- این endpoint **idempotent** است (PUT): همان بسته با همان تنظیمات = همان نتیجه.
- بعد از پاسخ موفق، کلاینت دوباره `GET learning/catalog` را صدا می‌زند و UI را از سرور بازسازی می‌کند؛ پس پاسخ درست این endpoint مستقیماً در کاتالوگ بعدی دیده می‌شود.
- اگر پاسخ خطا باشد، UI پیام «ذخیره نشد» نشان می‌دهد و تنظیمات محلی را **ذخیره نمی‌کند** (سرور تنها مالک state است).

### ۳.۹ `DELETE learning/packages/{packageId}/plan` — بازگشت به پلن پیشنهادی

| مورد | مقدار |
| --- | --- |
| بدنه | ندارد |
| پاسخ موفق | هر status در بازه‌ی 2xx (با بدنه یا `204` خالی؛ کلاینت بدنه را نمی‌خواند) |

معنی: تنظیمات شخصی کاربر برای این بسته حذف شود و پلن پیشنهادی Learnian (`recommended_daily_words` + `flashcards` + فعال) برگردد. بعد از موفقیت، کاتالوگ مجدداً خوانده می‌شود.

### ۳.۱۰ `POST auth/refresh` — تازه‌سازی توکن (snake_case)

| مورد | مقدار |
| --- | --- |
| Auth | بدون توکن (کلاینت مستقل و بدون Bearer) |
| بدنه | `{ "refresh_token": "..." }` |
| پاسخ موفق | `200` + `{ "access_token": "...", "refresh_token": "...", "token_type": "Bearer", "expires_in": 3600 }` |
| پاسخ ناموفق | هر status غیر 2xx یا بدنه‌ی نامعتبر → توکن پاک می‌شود و کاربر به صفحه‌ی ورود می‌رود |

همه‌ی فیلدها snake_case هستند، مثل بقیه‌ی قرارداد (DTOها در `features/auth/.../dto/AuthDto.kt` با `@SerialName` پیاده شده‌اند)؛ سرور باید دقیقاً همین نام‌ها را بفرستد.

رفتار کلاینت: روی `401` هر endpoint دیگر، یک‌بار refresh صدا زده می‌شود؛ اگر موفق باشد همان درخواست تکرار می‌شود و اگر ناموفق باشد توکن پاک و رویداد `SessionExpired` منتشر می‌شود؛ `SessionExpiryEffect` در `App.kt` شنونده‌ی آن است و کاربر را به صفحه‌ی ورود برمی‌گرداند. `refresh_token` چرخشی (rotation) پشتیبانی می‌شود: اگر مقدار جدید بفرستید، ذخیره می‌شود؛ اگر `null` بفرستید، همان قبلی می‌ماند.

---

## ۴. قرارداد پیشنهادی اندپوینت‌های موجودنشده

این بخش «قطعی» نیست، پیشنهاد کلاینت است تا بک‌اند دقیقاً چیزی را بسازد که اپ می‌تواند مصرف کند. کلاینت فعلاً برای این‌ها داده‌ی ساختگی یا محلی دارد.

### ۴.۱ `POST auth/otp/send`

```json
// Request
{ "phone_number": "09121234567" }

// 200 OK
{ "success": true, "expires_in": 120 }
```

- `phone_number`: همیشه نرمال‌شده به `09xxxxxxxxx` (۱۱ رقم، بدون `+98`).
- خطاها: `400` شماره‌ی نامعتبر، `429` تعداد درخواست زیاد (rate limit بر اساس شماره/IP).
- کلاینت فعلاً ۶۰۰ms `delay` می‌گذارد و همیشه موفق برمی‌گردد (`AuthRepositoryImpl.sendOtp`).

### ۴.۲ `POST auth/otp/verify`

```json
// Request
{ "phone_number": "09121234567", "code": "12345" }

// 200 OK
{
  "access_token": "eyJhbGciOi...",
  "refresh_token": "def50200...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "user": { "user_id": "usr_4567", "phone_number": "09121234567", "is_verified": true }
}
```

- `code` دقیقاً ۵ رقم (کلاینت خودش هم چک می‌کند).
- خطاها: `400` کد اشتباه (تعداد تلاش را محدود کنید)، `410` کد منقضی، `429` تلاش بیش از حد.
- این پاسخ همان چیزی است که در `TokenStorage` ذخیره می‌شود؛ برای این چهار endpoint، کلاینت DTOهای جدید با `@SerialName` خواهد ساخت، پس **snake_case** بفرستید (تنها استثنای کل API همان `auth/refresh` است).

### ۴.۳ `POST auth/password/verify`

```json
// Request
{ "phone_number": "09121234567", "password": "secret123" }

// 200 OK = همان پاسخ ۴.۲
```

رمز حداقل ۶ کاراکتر است (اعتبارسنجی فعلی کلاینت؛ سمت سرور هم اعمال شود).

### ۴.۴ `POST auth/logout`

```json
// Request (اختیاری ولی توصیه‌شده برای باطل‌کردن refresh token)
{ "refresh_token": "def50200..." }

// 200 OK
{ "success": true }
```

کلاینت در هر صورت توکن محلی را پاک می‌کند؛ این endpoint برای ابطال سمت سرور لازم است (دکمه‌ی خروج پروفایل فعلاً no-op است).

### ۴.۵ `GET home/dashboard` — داشبورد خانه (پیاده‌شده و متصل در `HomeRemoteApi`)

هم‌راستا با `docs/api/dashboard-v1.md`؛ فقط مقادیر اندازه‌گیری‌شده و بدون عدد ساختگی:

| فیلد | نوع | توضیح |
| --- | --- | --- |
| `user_name` | `string?` | نام نمایشی کاربر؛ `null` تا وقتی تنظیم نشده |
| `greeting_title` | `string?` | عنوان خوشامد پویا (بومی‌سازی‌شده بر اساس هدر `Accept-Language` و وضعیت فعالیت امروز) |
| `greeting_subtitle` | `string?` | زیرعنوان انگیزشی پویا متناسب با وضعیت یادگیری کاربر |
| `level_label` | `string?` | برچسب سطح CEFR، مثل `سطح B1 • Intermediate`؛ `null` تا وقتی انتخاب نشده |
| `streak_days` | `int` | روزهای زنجیره پیوسته (مرور + آزمون) |
| `reviews_today` | `int` | تعداد مرورهای ثبت‌شده امروز به وقت کاربر |
| `due_reviews` | `int` | تعداد کارت‌های مروری در نوبت امروز |
| `new_words_count` | `int` | تعداد واژه‌های جدید آماده یادگیری در صف |
| `retention_rate` | `int?` | درصد پاسخ‌های Good/Easy (۰..۱۰۰)؛ `null` قبل از اولین پاسخ |
| `total_points` | `int` | موجودی کل لورن (Lurn) کاربر |
| `points_today` | `int` | لورن کسب‌شده امروز به وقت کاربر |

```json
{
  "user_name": "پویا",
  "level_label": "سطح B1 • Intermediate",
  "streak_days": 4,
  "reviews_today": 12,
  "due_reviews": 7,
  "new_words_count": 10,
  "retention_rate": 86
}
```

### ۴.۶ `GET users/me` — پروفایل و هدر

پروفایل امروز هیچ لایه‌ی داده‌ای ندارد (فقط UI). شکل پیشنهادی:

```json
{
  "user_id": "usr_4567",
  "phone_number": "09121234567",
  "display_name": "شایان",
  "avatar_url": "https://cdn.learnian.com/avatars/4567.png",
  "level_label": "سطح B1 • Intermediate",
  "xp_points": 740,
  "streak_days": 12,
  "joined_at": "2025-08-01T10:00:00Z"
}
```

### ۴.۷ `GET config/app` — تنظیمات شروع اپ (Splash)

```json
{ "app_version": "1.4.0", "min_version": "1.2.0", "is_maintenance": false }
```

- اگر `is_maintenance = true` → صفحه‌ی تعمیرات؛ اگر نسخه‌ی اپ کمتر از `min_version` بود → آپدیت اجباری. (این منطق در UI هنوز پیاده نشده؛ `SplashRepositoryImpl` فقط مقادیر ثابت برمی‌گرداند.)

### ۴.۸ `GET learning/words` — کتابخانه‌ی کلمات

این لیست دیگر قرارداد آینده نیست: `ReviewApi.fetchMyWords()` آن را صفحه‌به‌صفحه
می‌خواند و هر ردیف `vocabulary_id` (UUID) را برای خواندن جزئیات برمی‌گرداند.
`GET words?word=` فقط یک واژه را می‌خواند و لیست نمی‌دهد.

---

## ۵. جدول جمع‌بندی enumها و محدودیت‌ها

| مفهوم | مقادیر/محدوده | مصرف‌کننده |
| --- | --- | --- |
| شماره تلفن | ۱۱ رقم، شروع با `09` (نرمال‌سازی از `+98`/`0098`/ارقام فارسی) | `ValidatePhoneNumberUseCase` |
| کد OTP | دقیقاً ۵ رقم | `VerifyOtpUseCase` |
| رمز عبور | حداقل ۶ کاراکتر | `AuthRepositoryImpl` |
| امتیاز FSRS | `1`=Again، `2`=Hard، `3`=Good، `4`=Easy | `FsrsRating` |
| `practice_mode` | `flashcards`، `quiz` | `PracticeMode.wireValue` |
| `daily_quota` | ۵ تا ۶۰ (پیش‌فرض ۲۰) | `MIN/MAX_DAILY_QUOTA` |
| `study_capacity` | پیش‌فرض ۴۰ | `DEFAULT_DAILY_CAPACITY` |
| نوع سؤال آزمون | `en_to_fa`، `fa_to_en`، `listening`، `sentence_blank`، `spelling` | `QuizQuestionType.wireValue` |
| روز هفته (آمار) | `sat`، `sun`، `mon`، `tue`، `wed`، `thu`، `fri` | `StatsMapper` |
| سطح تسلط | `mastered`، `reviewing`، `new` | `StatsMapper` |
| روند حافظه | `excellent`، `slow`، هر مقدار دیگر = `good` | `StatsMapper` |
| امنیت حافظه | `secure`، `at_risk`، هر مقدار دیگر = `moderate` | `StatsMapper` |
| `category` بسته | `general`، `exams`، `migration` | `LearningMappers` |
| `cefr_band` | `a1_a2`، `b1`، `b2`، `c1_c2` | `LearningMappers` |
| `icon_key` هم‌نشینی | `ship`، `sad`، `cancel`، هر مقدار دیگر = آیکون پیش‌فرض | `WordDetailSections` |

---

## ۶. ماتریس فیچر به API

| فیچر | اندپوینت مصرفی | رفتار فعلی و fallback |
| --- | --- | --- |
| `features/auth` | ⛔️ هیچ (mock) | تأخیر ساختگی + توکن mock؛ همه‌ی قراردادها در بخش ۴ |
| `features/splash` | ⛔️ هیچ (local) | `SplashConfigDto` با مقادیر ثابت |
| `features/intro` | ⛔️ هیچ (local) | سه اسلاید از منابع رشته‌ای؛ پرچم «دیده شد» در DataStore محلی |
| `features/home` | ⛔️ هیچ (local) | اعداد ثابت؛ DTO آماده است (بخش ۴.۵) |
| `features/learning` | `GET learning/catalog`، `PUT/DELETE .../plan` | کد remote کامل است، ولی DI فعلاً `DemoLearningApi` (in-memory) را bind می‌کند |
| `features/review` | `GET words?word={id}`، `POST .../reviews`، `POST .../bookmark`، `GET learning/words` | فقط داده‌ی سرور؛ در خطا حالت خطا/خالی نشان داده می‌شود و کش فقط آخرین پاسخ سرور است. نوشتن‌ها فقط بعد از تأیید سرور در UI اعمال می‌شوند. |
| `features/quiz` | `GET quiz/session`، `POST quiz/answers` | remote اول؛ در خطا/بدنه‌ی خالی → کاتالوگ محلی |
| `features/stats` | `GET stats/dashboard` | remote اول؛ در خطا/ناقص بودن سکشن‌ها → کاتالوگ محلی |
| `features/profile` | ⛔️ هیچ | UI ایستا؛ خروج بدون API |
| `shared` | هیچ | فقط ناوبری و تم |

---

## ۷. چک‌لیست تحویل به بک‌اند

- [ ] ۹ اندپوینت بخش ۲ با همین مسیرها و همین نام فیلدها (snake_case) پیاده شود.
- [ ] `POST auth/refresh` هم با snake_case (`access_token`، `refresh_token`، `token_type`، `expires_in`).
- [ ] همه‌ی پاسخ‌های نوشتن در بازه‌ی 2xx باشند؛ بدنه اختیاری است (`204` خالی هم مجاز است).
- [ ] کدهای وضعیت و قرارداد خطای یکسان (`message` + `code`).
- [ ] `review_progress.current_index` سمت سرور جلو برود؛ کلاینت هیچ‌وقت آن را تغییر نمی‌دهد.
- [ ] `fsrs_intervals.*_text` به‌صورت متن آماده و لوکالایز (فارسی) برگردد.
- [ ] `POST .../bookmark` و `PUT .../plan` ایدمپوتنت باشند.
- [ ] در `quiz/session`: `correct_option_id` همیشه یکی از `options[].id` باشد و `word` برای همه‌ی انواع پر باشد.
- [ ] زمان پاسخ به‌راحتی زیر ۱۰ ثانیه باشد (بهترین هدف: زیر ~۲ ثانیه)؛ timeout کلاینت `10_000ms` است و در خرابی واقعی، fallback به داده‌ی محلی by-design است.
- [ ] یک محیط mock/contract-test بر اساس همین نمونه‌های JSON برای تست کلاینت فراهم شود.
- [ ] `401` بدون امکان refresh باید رفتار یکنواخت داشته باشد (کلاینت پس از پاک‌شدن توکن، همه‌ی درخواست‌ها را بدون `Authorization` می‌فرستد).

---

## پیوست: محل تعریف هر قرارداد در کد

| قرارداد | فایل |
| --- | --- |
| Word detail | `features/review/src/commonMain/kotlin/com/learnian/review/data/dto/WordDetailDto.kt` |
| Review / bookmark | `features/review/src/commonMain/kotlin/com/learnian/review/data/remote/ReviewApi.kt` |
| Quiz session | `features/quiz/src/commonMain/kotlin/com/learnian/quiz/data/dto/QuizSessionDto.kt` |
| Quiz answers | `features/quiz/src/commonMain/kotlin/com/learnian/quiz/data/remote/QuizApi.kt` |
| Stats | `features/stats/src/commonMain/kotlin/com/learnian/stats/data/dto/StatsDashboardDto.kt` |
| Learning catalog + plan | `features/learning/src/commonMain/kotlin/com/learnian/learning/data/dto/LearningDtos.kt` |
| Learning endpoints | `features/learning/src/commonMain/kotlin/com/learnian/learning/data/remote/LearningRemoteApi.kt` |
| Home | `features/home/src/commonMain/kotlin/com/learnian/home/data/dto/HomeDashboardDto.kt` |
| Splash | `features/splash/src/commonMain/kotlin/com/learnian/splash/data/dto/SplashConfigDto.kt` |
| Auth refresh | `features/auth/src/commonMain/kotlin/com/learnian/auth/session/SessionRefresher.kt` |
| Base URL و محیط | `core-network/src/commonMain/kotlin/com/learnian/core/network/config/AppConfig.kt` |
| هدرها و نرمال‌سازی خطا | `core-network/src/commonMain/kotlin/com/learnian/core/network/util/KtorClientWrapper.kt` |
---

## Appendix — English quick reference

All paths are relative to `https://api-test.learnian.com/api/` (production: `https://api.learnian.com/api/`).
Every request carries `Authorization: Bearer <access_token>` when a session exists. JSON is **snake_case everywhere**, including `POST auth/refresh`. Responses are raw objects - no envelope. Non-2xx is treated as a failure; write endpoints may answer any `2xx` (a JSON body or an empty `204` - the client never reads write bodies). Client per-request timeout is **10s** (`AppConfig.API_TIMEOUT_MS`, plus a 30s Ktor safety net); on a real timeout/error the app falls back to bundled data (offline-first by design).

| Method | Path | Purpose | Request body | 200 response |
| --- | --- | --- | --- | --- |
| GET | `words?word={wordId}` | Full word detail | - | `WordDetail` (all fields optional) |
| POST | `words/{wordId}/reviews` | Submit FSRS grade | `{ rating: 1..4 }` | any 2xx (body ignored) |
| POST | `words/{wordId}/bookmark` | Idempotent bookmark | `{ bookmarked: bool }` | any 2xx (body ignored) |
| GET | `quiz/session` | One quiz round | - | `QuizSession` (5 question types) |
| POST | `quiz/answers` | Report one answer | `{ question_id, is_correct }` | any 2xx (body ignored) |
| GET | `stats/dashboard` | Whole stats tab | - | `StatsDashboard` (all 8 sections required) |
| GET | `learning/catalog` | Packages + enrollments | - | `{ packages[], enrollments[], study_capacity }` |
| PUT | `learning/packages/{packageId}/plan` | Save study plan | `{ daily_quota, practice_mode, is_active }` | any 2xx (body ignored) |
| DELETE | `learning/packages/{packageId}/plan` | Reset to recommended plan | - | any 2xx (body ignored) |
| POST | `auth/refresh` | Rotate tokens | `{ refresh_token }` | `{ access_token, refresh_token, token_type, expires_in }` |

Not implemented in the client yet (proposed contracts, see section 4): `POST auth/otp/send`, `POST auth/otp/verify`, `POST auth/password/verify`, `POST auth/logout`, `GET home/dashboard`, `GET users/me`, `GET config/app`, `GET words`.