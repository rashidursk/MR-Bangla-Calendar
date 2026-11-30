# MR Bangla Calendar v1.0.0
Native Kotlin / Material 3 starter. Offline Gregorian calendar and revised Bangladesh civil Bengali calendar (April 14 start). West Bengal dates, panjika, festivals, and APIs are NOT implemented. No internet permission. Upload all files including .github to a GitHub repository, then Actions > Build Android APK > Run workflow. Download artifact ZIP and extract APK. Local build: Gradle 8.9, JDK 17, Android SDK 35, `gradle :app:assembleDebug`. Debug APK only. Build and device tests have not been performed.

v1.2.0: horizontal month swipe, date interval calculator, Hijri Bengali formatting and manual offset, selected-date diary shortcut, Android 12+ system splash. Existing preferences retained. West Bengal verified panjika and holidays remain pending. Build/device testing pending.

## v1.3.0
System bar insets, icon cards, icon navigation, localized dashboard date. Existing preferences retained. Panjika, holiday and prayer data remain pending. Android build not tested.

## v1.7.0
Offline date-based personal events, upcoming list, deletion and calendar markers. Scheduled notifications are not implemented.

## v1.8.0
12 accent themes, AMOLED background, label font family selection, compact calendar and system bar contrast. Reminder notifications and verified panjika remain pending. Android build not tested.

## v1.9.0
Button contrast, theme swatches, calendar row height, diary/event JSON backup and merge restore. Existing keys are preserved. Android build not tested.

## v2.0.0
Monthly calculated Hijri calendar and home widget (Bangladesh civil dates, periodic refresh). Android build/device tests pending. West Bengal data, PDF and notifications not included.

## v2.1.0
Monthly PDF export via Android document picker; selected date text sharing. PDF uses Bangladesh civil dates, not West Bengal panjika. Android build and device rendering not tested.

## v2.2.0
Opt-in daily notification around 08:00, with today’s events and optional annual recurrence for all past events. Inexact alarm may be delayed. Android 13+ notification permission required. February 29 repeats only on leap years. Gregorian date only; West Bengal data remains unavailable.

## v2.4.0
Panjika screen supports local JSON import, merged by ISO Gregorian date. Each date maps to an object with Bengali keys বাংলা তারিখ and উৎস (required), plus optional তিথি, নক্ষত্র, যোগ, করণ. Imported data is explicitly unverified. No actual Panchang dataset is bundled. Existing Bangladesh calendar remains unchanged. Android build not tested.

## v2.5.0
Default region West Bengal; imported dates appear in dashboard, Gregorian grid, converter, sharing and PDF. Missing dates are explicitly unavailable. Bangladesh remains selectable. Optional উৎসব and ছুটি string fields in imported JSON appear in annual list, marked imported. No verified dataset or automatic download bundled. Widget still uses Bangladesh dates. Build/device testing pending.

## v2.6.0
Manual HTTPS JSON update with validation and 2 MB limit; no default feed or verified data. Region-aware widget refresh on app render. Missing dates use a dash in grid. Build/device tests pending.

## v2.8.0
Annual imported Panchang coverage report by month, including complete field count and missing Bengali dates. No verified dataset bundled.

## v3.0.0
Optional daily background HTTPS Panchang sync using JobScheduler; requires user-configured JSON URL. No verified dataset bundled. Android build not tested.

## v3.1.0
Ramadan list based on adjusted HijrahDate, cached Fajr/Maghrib, manual offline true-north Qibla bearing. No live compass. Android build not tested.

## v3.3.0
Prayer calculation settings and Ramadan monthly fetch; cache separated by method and school. Android build not tested.

## 3.4.0
Offline Bengali dates derived from PAC Bengal & Assam month starts, 2026-04-15 through 2027-04-13; imports override. Not full daily panchang. Source: https://packolkata.imd.gov.in/panchang/en/regional-calendars

## v3.5.0
Approximate offline Kolkata sunrise/sunset (IST), today highlight and selected-day Panjika shortcut. No new verified daily Panchang dataset.

## v3.6.0
Compact Material 3 buttons, icon navigation drawer, page transition, compact dashboard tiles and calendar cells. Existing data unchanged. Android build pending.

## v3.7.0
Festival search, category filters, calendar markers and selected-day details. Existing swipe retained. No new verified festival dataset.
