# Navigation — `com.learnian.core.ui.navigation`

تنها مرجع ناوبری اپ. این پکیج داخل `:core-view` است تا ساختار تکرارپذیر ناوبری (مسیرها، پشته، گذارها، بک سیستم) یک‌جا نگهداری شود و هیچ فیچری نسخه اختصاصی خودش را نسازد.

`:shared` (ریشه کامپوزیشن) تنها مصرف‌کننده‌ی ناوبری است؛ فیچرها فقط کال‌بک می‌گیرند (`onBackClick`, `onNavigateTo…`) و از `AppRoute` بی‌خبرند.

## فایل‌ها

| فایل | مسئولیت |
|---|---|
| `AppRoute.kt` | گراف تایپ‌شده مقاصد و پردیکت‌های `isSplash`/`isMainApp`/... |
| `NavController.kt` | پشته state-driven؛ `navigate`, `pop`, `popTo`, `replace`, `resetTo` |
| `NavHost.kt` | `AnimatedNavHost` |
| `Navigation.kt` | ماتریس گذارهای حرکت (`appRouteTransitionSpec`, `defaultNavTransitionSpec`) |
| `AppNavigator.kt` | API تایپ‌شده اپ + `rememberAppNavigator()` |
| `PlatformBackHandler.kt` | پل بک سیستم (`expect`/`actual`: اندروید Dispatcher، iOS no-op) |

## پشته (Stack)

یک پشته‌ی تک‌ریشه:

- `Splash` → با `replaceWith` به `Intro` یا `Auth` می‌رود (هیچ‌وقت برنمی‌گردد).
- `Intro`/`Auth` → با `replaceWith` به `MainApp` می‌روند.
- صفحه‌های فرزند (`WordReview`, `WordDetail`, `Quiz`, `PackageDetails`, `PackageSettings`) با `navigateTo` روی `MainApp` push می‌شوند.

`navigate` روی مقصدی که همین حالا بالای پشته است no-op است، پس دو بار تپ کردن یک صفحه را دوبار push نمی‌کند.

## API (`AppNavigator`)

| متد / ویژگی | رفتار |
|---|---|
| `navigateTo(route)` | push روی پشته |
| `replaceWith(route)` | جایگزینی مقصد فعلی بدون رشد پشته |
| `resetTo(route)` | پاک کردن پشته و شروع از ریشه (logout، بازیابی دیپ‌لینک) |
| `back()` | pop؛ در ریشه `false` برمی‌گرداند |
| `backTo(predicate)` | برگشت تا نزدیک‌ترین مقصد منطبق |
| `toIntro()`, `toAuth()` | گذارهای قیف ورود |
| `toMainApp(tab = Home)`, `toHome()` | ورود به پوسته تب‌ها / ریست به خانه |
| `toAuthRoot()` | ریست کامل استک به قیف ورود (انقضای نشست، خروج اجباری) |
| `toWordReview(wordId)`, `toWordDetail(wordId)`, `toQuiz()` | صفحه‌های فرزند مرور |
| `toPackageDetails(id)`, `toPackageSettings(id)` | صفحه‌های فرزند لرنینگ |
| `currentRoute`, `canGoBack`, `backStackDepth`, `backStack` | وضعیت زنده پشته |

## قرارداد بازگشت

1. صفحه فرزند: بک سیستم و دکمه هدر هر دو `navigator.back()` → بازگشت به صفحه قبل.
2. تب غیرخانه: بک سیستم به تب خانه برمی‌گردد (`MainAppScreen`).
3. تب خانه: بک سیستم اپ را می‌بندد (رفتار استاندارد اندروید).
4. قیف ورود (Auth): بک سیستم در مرحله کد تایید/رمز به مرحله شماره تلفن برمی‌گردد (`AuthIntent.ChangePhoneNumber`).
5. تاپ‌بار پوسته هیچ دکمه بازگشتی ندارد؛ صفحه‌های فرزند از `ClayScreenHeader` استفاده می‌کنند.
6. iOS: بک سیستم ندارد؛ خروج فقط از هدر صفحه.

## اتصال در ریشه

```kotlin
val navigator = rememberAppNavigator(AppRoute.Splash)

// بک سیستم: پشته را pop کن، نه فعالیت را ببند
PlatformBackHandler(enabled = navigator.canGoBack) { navigator.back() }

AnimatedNavHost(
    currentRoute = navigator.currentRoute,
    transitionSpec = appRouteTransitionSpec,
) { route ->
    when (route) {
        is AppRoute.Splash -> SplashScreen(
            onSplashFinished = { if (introDone) navigator.toAuth() else navigator.toIntro() },
        )
        is AppRoute.WordReview -> WordReviewScreen(
            wordId = route.wordId,
            onBackClick = { navigator.back() },
            onNavigateToWordDetail = { navigator.toWordDetail(it) },
        )
        is AppRoute.MainApp -> MainAppScreen(initialRoute = route)
        else -> Unit
    }
}
```

## افزودن صفحه جدید

1. مقصد را در `AppRoute.kt` اضافه کنید.
2. متد تایپ‌شده `toX(...)` را در `AppNavigator.kt` بگذارید.
3. شاخه `when (route)` در `App.kt` را وصل کنید.
4. صفحه را با `ClayScreenHeader(title, onBackClick)` بسازید.
5. بک سیستم را تست کنید: باید صفحه قبل را برگرداند، نه بستن اپ.

## ضدالگوها

- ساخت `NavController` یا پشته‌ی موازی داخل فیچر.
- صدا زدن مستقیم `replace`/`resetTo` از داخل صفحه‌ها.
- گذاشتن دکمه بازگشت در `ClayTopBar` (این نوار فقط برای ریشه تب‌هاست).
- نگه‌داشتن وضعیت ناوبری در ViewModel فیچر (ناوبری فقط state کامپوزیشن است).