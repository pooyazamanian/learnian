> [!IMPORTANT]
> **قوانین اصلی معماری و طراحی UI در پروژه:**
> ۱. تمام صفحات پروژه بر اساس سیستم **Claymorphism** پیاده‌سازی می‌شوند.
> ۲. **قانون ساخت کامپوننت‌های تعمیم‌یافته (General-Purpose) در `core-view` و پرهیز از رپرهای یکبار مصرف (No Disposable Wrappers)**:
>    - کامپوننت‌های پایه در `:core-view` (مانند `ClayTextField`, `ClayButton`, `ClayOtpInputField`) باید بسیار منعطف، پارامتریک و اسلات‌محور باشند (`leadingContent: (@Composable () -> Unit)?`, `trailingContent: (@Composable () -> Unit)?`, واریانت‌های رنگی و...).
>    - در صفحات فیچرها باید مستقیماً از همین کامپوننت‌های پایه استفاده و پارامترهای آن‌ها پیکربندی شود.
>    - **قانون طلایی**: ساخت کامپوننت‌های اختصاصی و رپرهای تک‌منظوره برای یک صفحه خاص (مانند `ClayPhoneTextField` یا `AuthGoogleSsoButton`) ممنوع است! هدف این است که `core-view` منبع واحد حقیقت (Single Source of Truth) باشد تا هر تغییری در ظاهر یا رفتار پایه، در کل اپلیکیشن خودکار و یکپارچه اعمال شود.
> ۳. **قانون جهت چپ‌به‌راست (Strict LTR) برای فیلدهای OTP و کدهای عددی**:
>    - در فیلدهای ورود کد تایید (OTP) یا کدهای عددی، جهت پر شدن خانه‌ها و ناوبری در تمام زبان‌ها (حتی در زبان‌های راست‌به‌چپ مثل فارسی و عربی) باید حتماً و الزاماً از چپ به راست (LTR) باشد.
> ۴. **قانون جامع چندزبانه و عدم هاردکد کردن رشته‌ها (Zero Hardcoded Strings & UiText)**:
>    - هیچ رشته متنی یا پیام خطایی نباید به صورت هاردکد در Composableها یا ViewModelها باشد.
>    - خطاهای اعتبارسنجی کلاینت (مانند طول نامعتبر شماره تلفن، پیش‌شماره نامعتبر ۰۹، فیلد الزامی) باید در لایه UseCase تولید و با ساختار `UiText.Resource(Res.string.*)` به لایه‌های بالاتر منتقل شوند تا با تغییر زبان سیستم، خطاها فوراً و به‌صورت داینامیک ترجمه شوند.
> ۵. **پرهیز از دستکاری Insets در `App.kt`**: هرگز مودیفایرهای تنظیم‌شده برای Insets، StatusBar، NavigationBar و IME در `Scaffold` فایل `App.kt` را دستکاری یا ریورت نکنید.
> ۶. **قانون ناوبری و دکمه بازگشت (Back Contract)**:
>    - تمام مسیرها فقط در `:core-view` → `com.learnian.core.ui.navigation` تعریف می‌شوند؛ فیچرها `AppRoute` نمی‌سازند و فقط کال‌بک می‌گیرند.
>    - بک سیستم باید پشته را pop کند (`PlatformBackHandler`) و **هیچ‌گاه** باعث بستن اپ نشود؛ ثبت `BackHandler` خام در فیچر ممنوع است.
>    - `ClayTopBar` هیچ دکمه/اسلات بازگشتی ندارد (ریشه تب‌ها). هر صفحه فرزند دکمه بازگشت را از `ClayScreenHeader` می‌گیرد.

---

## 🎨 ۱. سیستم رنگ‌ها (Color Spec)

### Light Clay Spec
- **Primary Lavender (`ClayPrimaryLavender`)**: `#5949C0` - رنگ اصلی برند، اکشن‌های اصلی، تگ‌های فعال.
- **Secondary Mint (`ClaySecondaryMint`)**: `#006B5C` - نشان‌دهنده یادگیری کامل، پاداش‌ها و تیک‌های موفقیت.
- **Tertiary Warm Amber (`ClayTertiaryAmber`)**: `#F3BE67` - نماد استریک روزانه، صندوقچه‌ها و دستاوردهای گیمفیکیشن.
- **Error / Again Peach (`ClayErrorPeach`)**: `#BA1A1A` - دکمه‌های تصحیح، اشتباهات و پیام‌های خطا.
- **Surface Cream (`ClayLightBackground`)**: `#F6F4FA` - پس‌زمینه نرم خمیری.
- **Container (`ClayLightContainer`)**: `#FFFFFF` - کارت‌ها و کانتینرهای شناور.
- **Sunken Groove (`ClayLightSunken`)**: `#EDE9F5` - شیارهای فرورفته اینپوت‌ها و ترک‌های پیشرفت.

### Dark Clay Spec
- **Surface**: `#1C1A29`
- **Container**: `#2A2739`
- **Vibrant Neon Clay (`ClayDarkVibrantNeon`)**: `#7666E3` - یاسی شبانه تنظیم‌شده برای کنتراست تیره.
- **Secondary Mint**: `#00A896`
- **Deep Inset Trench (`ClayDarkDeepTrench`)**: `#151320` - شیار گود شبانه برای ورودی‌ها.
- **Subtle Elevation Highlight**: `8%` opacity white reflex (`0x1AFFFFFF`).

---

## 📐 ۲. ماتریس رادیوس‌ها و فواصل (Ergonomic Radius Matrix)

شبکه پایه: **8pt Grid** (هیچ زاویه ۹۰ درجه‌ای در سیستم وجود ندارد):
- `AppCorners.XS` (8.dp) - کپ آیکون‌ها و تگ‌های بسیار کوچک
- `AppCorners.Small` (12.dp) - پدینگ تگ‌ها و بج‌ها
- `AppCorners.Medium` (16.dp) - پدینگ کارت‌های کوچک
- `AppCorners.Large` (20.dp) - دکمه‌های اصلی (`clay-btn`) و اینپوت‌ها (`clay-sunken`)
- `AppCorners.XL` (24.dp) - رادیوس کارت فلش‌کارت‌ها (`clay-card`)
- `AppCorners.XXL` (32.dp) - رادیوس مودال‌ها و داک پایینی (`clay-modal`)
- `AppCorners.Pill` (9999.dp) - چیپ‌ها و تگ‌های قرصی شکل

---

## 🧱 ۳. کاتالوگ المان‌ها (Component Catalog)

### ۱. دکمه‌ها (`com.learnian.core.ui.component.button`)
- **کلاس‌ها**: `ClayButton`, `ClayIconButton`, `ClayTextButton`
- **توضیحات**: پیاده‌سازی حالت `Surface 2 • Action Raised`. دارای انیمیشن فشردن لمسی (`scale = 0.96f`)، سایه سه‌بعدی شناور، و اسلات‌های منعطف برای آیکون‌های ابتدا و انتها (`leadingIcon`, `trailingIcon`).
- **واریانت‌ها (`ClayButtonVariant`)**:
  - `Primary`: دکمه بنفش اصلی برند برای اکشن‌های کلیدی.
  - `Secondary`: دکمه سبز نعنایی برای تایید و موفقیت.
  - `Tertiary`: دکمه کهربایی برای پاداش و گیمفیکیشن.
  - `Error`: دکمه قرمز برای عملیات خطرناک یا خروج.
  - `Surface`: دکمه سفید/روشن خمیری با سایه ملایم و متن تیره، ایده‌آل برای ورود با گوگل (SSO)، اکشن‌های فرعی و دکمه‌های ثانویه.
- **رپرهای صوتی**: `VoiceIconButton` (پوشش `ClayIconButton` با اندازه ۵۶dp) و `VoiceScaffold` (منسوخ؛ از `ClayScaffold` استفاده کنید) — [`component/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/README.md)
- **مستندات اختصاصی**: [`component/button/README.md`](file:///Users/pooya/StudioProjects/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/button/README.md)

### ۲. ورودی‌های متنی و شیارها (`com.learnian.core.ui.component.textfield`)
- **کلاس‌ها**:
  - `ClayTextField`: ورودی استاندارد شیاردار فرورفته (`Surface 0 • Inset Grooved`) و کاملاً تعمیم‌یافته (General-Purpose). دارای اسلات‌های باز `leadingContent: (@Composable () -> Unit)?` و `trailingContent: (@Composable () -> Unit)?` جهت افزودن بج‌های سفارشی (مانند پرچم و کد کشور `+98 🇮🇷`) یا آیکون‌ها بدون نیاز به ساخت کامپوننت‌های رپر جدید. پشتیبانی کامل از `textStyle`, `placeholderStyle`, پیام‌های خطای داینامیک و اکشن‌های کیبورد.
  - `ClayOtpInputField`: کامپوننت جنرال ورود کد تایید (OTP) فرورفته ۳بعدی ۵ رقمی (طول قابل پیکربندی) با کادر فعال رنگی هنگام فوکوس، انیمیشن فرورفتگی، چیدمان و پر شدن **الزاماً چپ به راست (Strict LTR)** در تمام زبان‌ها و فراخوانی خودکار رویداد `onComplete`.
- **مستندات اختصاصی**: [`component/textfield/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/textfield/README.md)

### ۳. کارت‌ها (`com.learnian.core.ui.component.card`)
- **کلاس**: `ClayCard`
- **توضیحات**: پیاده‌سازی حالت `Surface 1 • Resting Float`. دارای سایه شناور نرم و هایلایت سفید بالای کارت.
- **مستندات اختصاصی**: [`component/card/README.md`](file:///Users/pooya/StudioProjects/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/card/README.md)

### ۴. نوار پیشرفت (`com.learnian.core.ui.component.progress`)
- **کلاس**: `ClayProgressBar`
- **توضیحات**: نوار پیشرفت خمیری با شیار فرورفته و شناور خمیری متحرک.
- **مستندات اختصاصی**: [`component/progress/README.md`](file:///Users/pooya/StudioProjects/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/progress/README.md)

### ۵. نوار بالایی (`com.learnian.core.ui.component.topbar`)
- **کلاس**: `ClayTopBar`
- **توضیحات**: نوار عنوان شناور بالای صفحه بر اساس استانداردهای گیمفیکیشن و لرنینگ. شامل نمایش لوگوی اختصاصی لرنیان، انیمیشن عمودی تغییر عنوان، بج‌های قرصی استریک روزانه (`🔥`) و الماس‌ها (`💎`)، و دکمه گرد پروفایل.
- **قانون بازگشت**: این نوار مخصوص «پوسته تب‌ها» است و **هیچ اسلات یا دکمه بازگشتی ندارد** (خانه پشته‌ای برای برگشت ندارد). صفحات فرزند دکمه بازگشت خود را از `ClayScreenHeader` می‌گیرند (بخش ۱۸).
- **مستندات اختصاصی**: [`component/topbar/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/topbar/README.md)

### ۶. نوار پایینی (`com.learnian.core.ui.component.bottombar`)
- **کلاس‌ها**: `ClayBottomBar`, `ClayBottomNavItem`
- **توضیحات**: داک پایینی فرورفته خمیری با آیتم‌های انتخابی برجسته و انیمیشن مقیاس.
- **مستندات اختصاصی**: [`component/bottombar/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/bottombar/README.md)

### ۷. کانتینر اصلی صفحه (`com.learnian.core.ui.component.scaffold`)
- **کلاس**: `ClayScaffold`
- **توضیحات**: کانتینر اصلی صفحات اپلیکیشن بر اساس پالت رنگی و استانداردهای Claymorphism.
- **مستندات اختصاصی**: [`component/scaffold/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/scaffold/README.md)

### ۸. چیپ‌های وضعیت و بج‌ها (`com.learnian.core.ui.component.chip`)
- **کلاس**: `ClayStatusChip`
- **توضیحات**: چیپ‌های قرصی خمیری چندکاره (`clay-pill`) با پشتیبانی از دو استایل مجزا:
  - **`ClayChipStyle.Resting` (حالت پیش‌فرض تاپ‌بار)**: کپسول‌های شناور نرم و لطیف با سایه ملایم و گسترده (`clayRestingFloat`) که برای نشان‌های خلوت مانند الماس و استریک تاپ‌بار استفاده می‌شود.
  - **`ClayChipStyle.Embossed` (حالت سه‌بعدی برجسته)**: کپسول‌های برآمده و حجیم خمیری (`clayPillRaised`) دارای سایه عمیق دوبل، گرادیان نوری بدنه، هایلایت بازتابی لبه بالا و کادر متناسب برای بج‌های عضویت و لول‌های پیشرفت در کارت‌ها و پروفایل.
- **مستندات اختصاصی**: [`component/chip/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/chip/README.md)

### ۹. آیکون پایه (`com.learnian.core.ui.component.icon`)
- **کلاس**: `BaseIcon`
- **توضیحات**: مولفه مرکزی و پایه برای تمام آیکون‌های اپلیکیشن. پشتیبانی از `DrawableResource`, `ImageVector`, `Painter`. الزامی است تمامی آیکون‌های پروژه از طریق این کامپوننت فراخوانی شوند.
- **مستندات اختصاصی**: [`component/icon/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/icon/README.md)

### ۱۰. تصویر پایه (`com.learnian.core.ui.component.image`)
- **کلاس**: `BaseImage`
- **توضیحات**: مولفه مرکزی و پایه برای تمام تصاویر اپلیکیشن با امکان اعمال تنظیمات، مودیفایرها، بارگذاری ناهمگام آدرس شبکه (Server Image URL) با Fallback خودکار به DrawableResource و کشینگ سراسری.
- **مستندات اختصاصی**: [`component/image/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/image/README.md)

### ۱۱. دکمه رادیویی و کارت انتخابی (`com.learnian.core.ui.component.radio`)
- **کلاس‌ها**: `ClayRadioButton`, `ClayRadioCard`
- **توضیحات**: کنترل‌های انتخاب تک‌گزینه‌ای خمیری با انیمیشن فنری مقیاس و رنگ، به همراه کارت تعاملی کامل برای لیست‌های گزینه‌ای (لهجه صوتی، انتخاب پلن و...).
- **مستندات اختصاصی**: [`component/radio/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/radio/README.md)

### ۱۲. کلید تغییر وضعیت خمیری (`com.learnian.core.ui.component.switch`)
- **کلاس**: `ClaySwitch`
- **توضیحات**: کلید تاگل خمیری ۳بعدی با شیار فرورفته (`clayInsetGrooved`) و کلید لغزنده شناور (`clay-thumb`) با انیمیشن روان تغییر وضعیت.
- **مستندات اختصاصی**: [`component/switch/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/switch/README.md)

### ۱۳. اسلایدر چندگزینه‌ای سگمنتد (`com.learnian.core.ui.component.segmented`)
- **کلاس‌ها**: `ClaySegmentedSlider`, `ClaySegment`
- **توضیحات**: اسلایدر تعاملی چندگزینه‌ای خمیری با شیار فرورفته (`clayInsetGrooved`) و نشانگر لغزان ۳بعدی برآمده (`clayActionRaised`) با فیزیک جهشی فنری (`spring`). پشتیبانی کامل از جهت‌های RTL و LTR، متن، آیکون و محتوای بصری دلخواه (نظیر پیش‌نمایش اندازه قلم یا تم‌های سیستم).
- **مستندات اختصاصی**: [`component/segmented/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/segmented/README.md)

### ۱۴. نوار ناوبری ستونی تبلت و دسکتاپ (`com.learnian.core.ui.component.navrail`)
- **کلاس‌ها**: `ClayNavRail`, `ClayNavRailItem`
- **توضیحات**: داک ستونی عمودی خمیری شناور برای تبلت‌ها، حالت افقی گوشی (Landscape)، تاشوها و دسکتاپ. دارای چیدمان خودکار در سمت راست در زبان‌های RTL (فارسی) و سمت چپ در زبان‌های LTR (انگلیسی)، پشتیبانی از هدر لوگو، اسکرول ایمن در ارتفاع‌های کم، و آیتم‌های ۳بعدی خمیری با انیمیشن فنری.
- **مستندات اختصاصی**: [`component/navrail/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/navrail/README.md)

### ۱۵. سایدبار ناوبری داشبورد تبلت و دسکتاپ (`com.learnian.core.ui.component.sidebar`)
- **کلاس‌ها**: `ClaySidebar`, `ClaySidebarItem`
- **توضیحات**: پنل سایدبار تخت و یکدست (Flat Dashboard Drawer) متصل به لبه صفحه (سمت راست در فارسی / RTL و سمت چپ در انگلیسی / LTR) برای تبلت‌ها، حالت افقی گوشی‌ها و دسکتاپ به سبک داشبوردهای مدرن. شامل خط جداکننده ستونی ظریف، آیتم‌های عریض تعاملی افقی (آیکون + عنوان کنار هم) با پیل برجسته سه‌بعدی بنفش هنگام انتخاب، انیمیشن لمسی، و بخش هدر و فوتر اختصاصی.
- **مستندات اختصاصی**: [`component/sidebar/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/sidebar/README.md)

### ۱۶. کارت‌های آماری و متریک خمیری (`com.learnian.core.ui.component.stats`)
- **کلاس‌ها**: `ClayStatCard`, `ClayStatsRow`, `ClayStatCardVariant`, `ClayDonutChart`, `ClayBarChart`, `ClayDonutSegment`, `ClayBarChartBar`
- **توضیحات**: کارت‌های متریک و آماری خمیری سه‌بعدی و ماژولار مناسب برای صفحه اصلی، صفحه مرور، جزئیات دسته‌ها و جعبه لایتنر. پشتیبانی از سه تم رنگی اصلی (بنفش، نعنایی و کهربایی)، آیکون اختصاصی در هدر، مقادیر عددی بزرگ برجسته با واحد کوچک کنار عدد (`valueSuffix`)، زیرعنوان واحد، بج درصدی انتها، و مینی نوار پیشرفت خمیری گود رفته (`ClayProgressBar`).
- **نمودارها**: `ClayDonutChart` حلقه‌ی خمیری با ترک گود، قوس‌های برجسته‌ی براق (سایه‌ی رنگی نرم + گرادیان روشن‌به‌تیره + ریم درخشان) و محتوای مرکزی اسلات‌محور (برای تفکیک تسلط واژگان)، و `ClayBarChart` شیارهای فرورفته با فیل قرصی برجسته و برجسته‌سازی ستون فعال (برای فعالیت هفتگی).
- **مستندات اختصاصی**: [`component/stats/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/stats/README.md)

### ۱۷. بنر و کارت قهرمان مرور هوشمند FSRS (`com.learnian.core.ui.component.review`)
- **کلاس**: `ClayReviewBannerCard`
- **توضیحات**: کارت بنر تعاملی خمیری ۳بعدی جهت شروع مرورهای مبتنی بر الگوریتم‌های تکرار فاصله‌دار (FSRS v5). دارای بج تگ وضعیت در بالا، عنوان و متن توضیحی انگیزشی، تصویر سه‌بعدی زاویه‌دار دفترچه در حاشیه، و دکمه اکشن بزرگ خمیری ۳بعدی شامل نشان زمان تخمینی، متن شروع و آیکون موشک.
- **مستندات اختصاصی**: [`component/review/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/review/README.md)

### ۱۸. هدرهای بخش و صفحه (`com.learnian.core.ui.component.header`)
- **کلاس‌ها**: `ClaySectionHeader`, `ClayScreenHeader`
- **توضیحات**: هدر یکسان و مشترک تمام صفحه‌ها. `ClaySectionHeader` عنوان (و زیرعنوان اختیاری) یک بخش درون‌صفحه‌ای را با اسلات `trailing` (آیکون یا اکشن) رندر می‌کند و `ClayScreenHeader` هدر بالای صفحات فرزند (جزئیات، تنظیمات) با دکمه بازگشت ۴۲dp و اسلات اکشن سمت مقابل است. هر دو فقط از توکن‌های `AppTypography` و `ClayTheme.colors` استفاده می‌کنند و به‌صورت RTL-first چیده می‌شوند.
- **قانون صفحه‌های فرزند**: هر صفحه‌ای که روی تب‌بار هل داده می‌شود (بدون باتم‌بار سراسری) باید هدر خود را از `ClayScreenHeader` بسازد؛ ساخت دکمه بازگشت یا ردیف عنوان اختصاصی ممنوع است.
- **مستندات اختصاصی**: [`component/header/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/header/README.md)

### ۱۹. کاشی انتخاب‌شونده فشرده (`com.learnian.core.ui.component.tile`)
- **کلاس**: `ClaySelectableTile`
- **توضیحات**: کاشی خمیری فشرده برای انتخاب یک مقدار از میان چند گزینه در یک ردیف (سهمیه واژه روزانه، درصد سهم، پلن پیشنهادی). عنوان الزامی، زیرنویس اختیاری (`subtitle`) و وضعیت `selected` که با رنگ برند و سایه رنگی نمایش داده می‌شود. برای گزینه‌های تمام‌عرض از `ClayRadioCard` و برای انتخاب پیوسته از `ClaySegmentedSlider` استفاده شود.
- **مستندات اختصاصی**: [`component/tile/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/tile/README.md)

### ۲۰. توست و میزبان پیام (`com.learnian.core.ui.component.toast`)
- **کلاس‌ها**: `ClayToast`, `ClayToastHost`, `ClayToastHostState`, `ClayToastData`, `ClayToastType`, `rememberClayToastHostState`, `LocalClayToastHost`
- **توضیحات**: پیل پیام شناور خمیری با چهار نوع `Success`, `Error`, `Warning`, `Info`، انیمیشن فنری ورود/خروج و میزبان بالای صفحه. پیام‌ها همیشه از `UiText` می‌آیند (خروجی `asStringAsync()` بیرون از `updateState`) و `BaseScreen` میزبان را خودکار می‌چسباند.
- **مستندات اختصاصی**: [`component/toast/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/component/toast/README.md)

---

## 🎨 ۴. مدیریت تم داینامیک، فونت، مقیاس و زبان (`AppPlatformTheme`)

کامپوننت `AppPlatformTheme` در `com.learnian.core.ui.theme` به طور کامل به `UserSettings` و لایه DataStore متصل است:
- **حالت‌های تم (ThemeMode)**:
  - `SYSTEM`: هماهنگ با تم تاریک/روشن سیستم عامل
  - `LIGHT`: تم روشن خمیری
  - `DARK`: تم تیره شبانه نئونی
  - **پشتیبانی از تم‌های سفارشی (Custom Themes)**: از طریق `CustomThemeRegistry` برای اضافه کردن تم‌های رنگی در آینده.
- **زبان و جهت صفحه (AppLanguage & LayoutDirection)**:
  - `FA`: راست‌چین (RTL)
  - `EN`: چپ‌چین (LTR)
- **مقیاس داینامیک فونت (FontSizeScale)**:
  - `SMALL` (0.88x)
  - `MEDIUM` (1.0x پیش‌فرض)
  - `LARGE` (1.15x)
- **فونت‌های پشتیبانی‌شده (AppFont)**:
  - `DEFAULT`, `VAZIR`, `IRANYEKAN`

---

## 🧭 ۵. ناوبری، مدیریت بک و صفحه‌های فرزند (`com.learnian.core.ui.navigation`)

ناوبری اپ کاملاً در `:core-view` متمرکز است و از پشته تک‌ریشه‌ای استفاده می‌کند: `Splash` → `Intro`/`Auth` → `MainApp` (پوسته تب‌ها) → صفحه‌های فرزند.
`:shared` تنها جایی است که ناوبری را می‌شناسد؛ **هیچ ماژول فیچری نباید `AppRoute` بسازد یا از ناوبری مطلع باشد** — فیچرها فقط کال‌بک (`onBackClick`, `onNavigateTo…`) می‌گیرند.

### ساختار فایل‌ها

| فایل | مسئولیت |
| --- | --- |
| `AppRoute.kt` | گراف تایپ‌شده مقاصد (`Splash`, `MainApp`, `Intro`, `Auth`, `WordReview`, `WordDetail`, `Quiz`, `PackageDetails`, `PackageSettings`) و پردیکت‌های `isSplash`/`isMainApp`/... |
| `NavController.kt` | پشته state-driven: `navigate` (push)، `pop`، `popTo`، `replace`، `resetTo`، `canPop`، `depth` |
| `NavHost.kt` | `AnimatedNavHost` که `currentRoute` را رندر می‌کند |
| `Navigation.kt` | ماتریس گذارهای حرکت (`appRouteTransitionSpec`, `defaultNavTransitionSpec`) |
| `AppNavigator.kt` | API تایپ‌شده اپ + `rememberAppNavigator()` |
| `PlatformBackHandler.kt` | پل بک سیستم (`expect`/`actual`) |

### API ناوبری (`AppNavigator`)

| متد / ویژگی | رفتار |
| --- | --- |
| `navigateTo(route)` | push روی پشته (صفحه فرزند) |
| `replaceWith(route)` | جایگزینی مقصد فعلی؛ مقصد قبلی در پشته نمی‌ماند (Splash → Intro/Auth، Auth → MainApp) |
| `resetTo(route)` | پاک کردن کل پشته و شروع از ریشه (خروج از حساب، بازیابی دیپ‌لینک) |
| `back()` | pop؛ در ریشه `false` برمی‌گرداند |
| `backTo(predicate)` | برگشت تا نزدیک‌ترین مقصد منطبق |
| `toIntro()`, `toAuth()`, `toMainApp(tab)`, `toHome()`, `toAuthRoot()` | گذارهای قیف ورود و پوسته (`toAuthRoot` = ریست کامل به ورود) |
| `toWordReview(wordId)`, `toWordDetail(wordId)`, `toQuiz()` | صفحه‌های فرزند مرور |
| `toPackageDetails(id)`, `toPackageSettings(id)` | صفحه‌های فرزند لرنینگ |
| `canGoBack`, `backStackDepth`, `backStack`, `currentRoute` | وضعیت زنده پشته |

### قرارداد دکمه بازگشت (Back Contract)

1. **صفحه فرزند** (روی `MainApp` پوش‌شده): بک سیستم و دکمه بازگشت هدر هر دو `navigator.back()` را صدا می‌زنند؛ بنابراین اپ بسته نمی‌شود.
2. **تب غیرخانه**: بک سیستم به تب «خانه» برمی‌گردد (`PlatformBackHandler` داخل `MainAppScreen`).
3. **تب خانه (ریشه)**: بک سیستم اپ را می‌بندد؛ این رفتار استاندارد اندروید است و هندلر عمداً غیرفعال می‌شود.
4. **قیف ورود (Auth)**: بک سیستم در مرحله کد تایید/رمز، به مرحله شماره تلفن برمی‌گردد (نه بستن اپ)؛ همان `AuthIntent.ChangePhoneNumber` که دکمه هدر می‌فرستد.
5. **تاپ‌بار پوسته** هیچ دکمه بازگشتی ندارد (خانه مقصد بازگشت ندارد). هر صفحه فرزند باید هدر بازگشت خود را از `ClayScreenHeader` بسازد (بخش ۱۸).
6. **iOS**: بک سیستم وجود ندارد؛ خروج فقط از هدر صفحه انجام می‌شود (`PlatformBackHandler` روی iOS no-op است).

### چک‌لیست افزودن صفحه جدید

1. مقصد جدید را در `AppRoute.kt` اضافه کنید (در صورت نیاز `data class` با آرگومان).
2. یک متد تایپ‌شده در `AppNavigator.kt` بگذارید (`toX(...)`).
3. در `App.kt` شاخه `when (route)` و کال‌بک‌های `onBackClick`/`onNavigateTo…` را وصل کنید.
4. صفحه فرزند را با `ClayScreenHeader(title = …, onBackClick = onBackClick)` بسازید.
5. بک سیستم را روی همان صفحه تست کنید: باید به صفحه قبل برگردد، نه بستن اپ.

- **مستندات اختصاصی**: [`navigation/README.md`](file:///Volumes/pooya/project/learnian/core-view/src/commonMain/kotlin/com/learnian/core/ui/navigation/README.md)

---

## 🛠 نحوه استفاده در صفحات جدید

```kotlin
import com.learnian.core.ui.theme.AppPlatformTheme
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.textfield.ClayTextField

@Composable
fun SampleScreen() {
    AppPlatformTheme {
        ClayCard {
            Column {
                ClayTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = "نام کاربری"
                )
                ClayButton(
                    onClick = { /* action */ },
                    variant = ClayButtonVariant.Primary
                ) {
                    Text("تایید")
                }
            }
        }
    }
}
```

---

## ۲۲. BaseScreen & LoadableUiState (حفظ کش و عدم پرش صفحه)
کلاس پایه صفحات با مدیریت وضعیت MVI بدون پاک شدن داده‌های قبلی در زمان رفرش یا خطای شبکه. توست از سرویس مشترک `ClayToastHostState` می‌آید (بخش ۲۰):

```kotlin
data class MyState(
    override val isLoading: Boolean = false,
    override val data: MyData? = null,
    override val cachedData: MyData? = null,
    override val errorMessage: String? = null,
    override val supportsCache: Boolean = true,
    override val isRefreshing: Boolean = false,
) : LoadableUiState<MyData>

@Composable
fun MyScreen(viewModel: MyViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val toastHost = rememberClayToastHostState()

    BaseScreen(
        state = state,
        isRefreshing = state.isRefreshing,
        toastHostState = toastHost,
        onRefresh = { viewModel.dispatch(MyIntent.Refresh) },
        onRetry = { viewModel.dispatch(MyIntent.Retry) }
    ) { data ->
        // رندر صفحه با امنیت کامل و حفظ کش در زمان رفرش
    }
}
```

### لودینگ اسکلتی Shimmer (`com.learnian.core.ui.component.shimmer`)
- `rememberShimmerBrush()`: برس متحرک با رنگ‌های Clay (`surfaceSunken` → `surface`)؛ در هر اسکلت **یک‌بار** ساخته و بین باکس‌ها پاس داده می‌شود تا یک انیمیشن کل صفحه را حرکت دهد.
- `ShimmerBox` / `ShimmerCard` (هم‌اندازه `ClayCard` با رادیوس `XL`) / `ShimmerCircle` (آواتار و چیپ آیکن): باکس‌های سایه‌دار به‌اندازه محتوای واقعی.
- `BaseScreen` به‌صورت پیش‌فرض `BaseLoadingIndicator` (اسکلت عمومی: هدر + کارت اصلی + ردیف‌ها) را نشان می‌دهد؛ هر صفحه با `loadingContent = { XxxSkeleton() }` اسکلت خودش را می‌دهد که آینه چیدمان واقعی همان صفحه است (هوم، مرور، جزئیات واژه، کتابخانه مرور، آمار، کوئیز، یادگیری، جزئیات/تنظیمات بسته، پروفایل، اینترو).

---

## ۲۳. Auth & Adaptive Funnel (`features:auth`)
- **ماژول**: `:features:auth`
- **کلاس‌های کلیدی**: [`AuthScreen`](class://com.learnian.auth.presentation.ui.AuthScreen), [`PhoneInputContent`](class://com.learnian.auth.presentation.component.PhoneInputContent), [`OtpVerificationContent`](class://com.learnian.auth.presentation.component.OtpVerificationContent), [`PasswordInputContent`](class://com.learnian.auth.presentation.component.PasswordInputContent).
- **رفتار تطبیقی (Adaptive)**:
  - در حالت موبایل (`< 600dp`): فرم فول‌اسکرین اسکرول‌شونده با هندلینگ کامل `statusBarsPadding`، `navigationBarsPadding` و `imePadding`.
  - در حالت تبلت، افقی و دسکتاپ (`>= 600dp`): باکس مرکزی کلیمورفیک با عرض حداکثر `440.dp` و سایه عمیق ۳بعدی.
- **وضعیت‌های فعال و آماده‌باش**:
  - مرحله ۱ (فعال): ورود شماره موبایل و دکمه گوگل SSO.
  - مرحله ۲ (فعال): فیلدهای ۵تایی ارگونومیک کد OTP با تایمر معکوس و امکان ویرایش شماره.
  - مرحله ۳ (آماده‌باش/کامنت‌شده): رمز عبور و ایمیل.
- **قوانین متن‌ها و بومی‌سازی (String Resources & Localization)**:
  - هرگز هیچ متن یا پیامی به صورت هاردکد در Composableها یا ViewModels قرار نمی‌گیرد؛ تمام متن‌ها باید از طریق `stringResource(Res.string.*)` فراخوانی شوند.
  - خطاهای تولید شده سمت کلاینت (اعتبارسنجی شماره، طول کد تایید و ...) در قالب `UiText.Resource(Res.string.*)` از لایه UseCase برگردانده شده و در UI از طریق `asString()` نمایش می‌یابند.



