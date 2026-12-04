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

## v3.8.0 — Independent offline astronomical panjika
- New pure Kotlin AstroPanjika computes sunrise tithi, paksha, nakshatra, yoga, karana and lunar rashi for 2000–2050 using a low-precision Sun/Moon model and approximate Lahiri ayanamsa. Kolkata, IST only. Existing imported/PAC information is displayed separately; no third-party APK data or code included.
- Astronomical model reference: https://stjarnhimlen.se/comp/ppcomp.html ; field definitions: https://github.com/surendrajat/panchang/blob/main/docs/METHODOLOGY.md .
- This is not a verified traditional almanac. Transition times, observance rules and auspicious ceremony dates are not provided. Existing PAC Bengali date coverage remains unchanged.
- Standalone Kotlin compilation and comparison at the same approximate sunrise instant against Swiss Ephemeris Moshier/Lahiri over all 730 civil dates of 2026–2027: tithi 728, nakshatra 730, yoga 729, karana 728, lunar rashi 729 matches. Swiss Ephemeris used solely as a development comparison, not included in the app. Full Android build and device testing pending.

## v3.9.0 — City-based Panjika and transitions
- Ten West Bengal city presets, fixed IST, no location permission required. Defaults to Kolkata; selection persists separately from prayer settings.
- Approximate first end time of the sunrise tithi, nakshatra, yoga and karana, up to 48 hours after sunrise. Next-day labels are shown. Minute resolution is not a guarantee of minute accuracy.
- Sunrise-based annual list of Purnima, Amavasya and Ekadashi tithis, not an observance/fasting calendar. Tithis absent at sunrise can be omitted.
- Traditional daylight windows Rahu Kala, Yamaganda and Gulika: https://vedicdrishti.in/panchang/methodology . Barabela/Kalabela not included.
- Kotlin standalone test: 7,300 city/date cases in 2026–2027; 29,200 transition outputs passed availability and range checks. This is not a validation of astronomical accuracy. Full Android build/device test pending. Existing PAC coverage and stored data unchanged.

## v4.0.0 — Daily Panjika
- Daily cards, previous/today/next, daily PDF and text sharing (approximate calculations).
- Widget shows approximate sunrise tithi at sufficient widget height; tap opens daily panjika.
- Combined day bands and night bands from weekday eighths described at https://cs.rkmvu.ac.in/~tamal/jyotisha/barbela.html ; the solar convention here remains the existing apparent sunrise, so times can differ.
- No fabricated festival or ceremony dates, no Amrita/Mahendra timings; imported data remains separate.
- Android build and PDF/widget visual testing required. No dependencies or preference schema changed.
- Smoke test (2026–2027, ten cities): 7,300 city/date cases, 29,200 transition results, 23,980 traditional time bands checked for availability and bounds, not astronomical accuracy. Pure Kotlin compiled successfully.

## v4.1.0 — Annual lists, calendar tithi and expanded widget
- Calendar cells can show approximate sunrise tithi (compact paksha/number labels, with legend and full selected-day summary). Toggle persists in `grid_tithi` (default enabled).
- Festival list has previous/next year controls and a month filter. Cached parsed imported JSON avoids repeatedly parsing the entire data on every day lookup.
- New annual ceremony menu, reachable from Home/More and daily Panjika, with year/category filters. Optional string fields in existing dated import rows: `অমৃতযোগ`, `মাহেন্দ্রযোগ`, `বিবাহ`, `অন্নপ্রাশন`, `গৃহপ্রবেশ`, `যাত্রা বিচার`, `দিকশূল`. Existing required `বাংলা তারিখ` and `উৎস` remain. These fields are shown in daily report/PDF/share and annual list with source; no ceremony dates are automatically declared or supplied. Only import data you are authorized to reuse and verify local applicability.
- Taller home widgets show approximate nakshatra and tithi end as well as tithi. Smaller widgets retain compact layout.
- PAC Bengali date coverage unchanged (2026-04-15 through 2027-04-13). No new verified festival or ceremony dataset. No third-party APK data or source used.
- Pure Kotlin smoke tests passed (7,300 city/date cases including compact tithi label checks; 29,200 transition results; 23,980 traditional time bands). These check availability, bounds and label consistency, not accuracy against an authoritative almanac. Android build, UI, import/PDF and device widget testing pending.

## v4.2.0 — solar calendar extension
- West Bengal dates: imported entries first, then PAC 2026–27 month starts (previous official coverage retained, 2026-04-15 through 2027-04-13), then independent estimated dates for civil years 2000–2050. The estimate uses the civil day after the approximate sidereal solar ingress. Special regional boundary conventions and higher precision ephemerides are not implemented; dates near boundaries can differ. Sources are distinguished per date and in the widget.
- PAC month table: https://packolkata.imd.gov.in/panchang/en/regional-calendars
- Solar rashi at selected-city sunrise and next/current civil-day ingress in IST, included in daily screen and exports; approximate, not a muhurta.
- Bengali month seven-column grid, lunar highlights, separate imported panjika JSON backup and merge-only restore (existing dates retained, 16 MB restore limit; no calculated records exported). Existing diary/event backup unchanged.
- Pure Kotlin tests: SolarCalendarTest and PanjikaSmokeTest passed. 18,628 dates, 612 month transitions, 612 ingress boundaries, 12 PAC month starts; previous 7,300 city/day, 29,200 change, and 23,980 band checks passed. These are internal consistency checks, not an external ephemeris accuracy benchmark. Full Android build, rendering and on-device backup/restore not tested here.

## v4.3.0 — Offline Moon details
- Selected-date moon phase at 12:00 IST, approximate illuminated percentage, eight symbolic phase icons (not actual sky orientation).
- City-specific moonrise/moonset on the civil IST date; days without an event are shown explicitly. Flat sea-level horizon and standard refraction; terrain and weather may alter observation.
- Moon details included in daily report, PDF and text sharing. Supported years 2000–2050.
- Model references: https://stjarnhimlen.se/comp/ppcomp.html and https://aa.usno.navy.mil/faq/RST_defs . No third-party app database used.
- `tests/MoonTimesTest.kt` validates 7,300 city/date cases in 2026–27. Android build and on-device test still required.
- Amrit/Mahendra yoga and ceremony dates remain import-only; no unverified rules added. Bengali annual reminders and direction rules not changed.

## v4.4.0 — Prayer countdown and optional reminders
- Live next-prayer countdown on Home and Prayer screens; Fajr cutoff and Maghrib countdown on Ramadan screen. India/IST, saved city and selected method/school. The Ramadan countdown uses the actual current date, not the displayed historical year.
- Existing prayer-cache keys and text are preserved. Missing or malformed data results in a prompt rather than invented timings. Fetch today and tomorrow together to support rollover.
- Optional prayer reminders default OFF. Inexact Android alarms use cached times only and may be delayed; alerts more than 10 minutes late are suppressed. No new exact-alarm permission. Schedule on app resume, cache update, settings change and supported system broadcasts. Collect fresh timings regularly; this release does not automatically download prayer times in background.
- JVM test: `kotlinc app/src/main/java/com/mrvisiontech/banglacalendar/PrayerCountdown.kt tests/PrayerCountdownTest.kt -include-runtime -d prayer-test.jar && java -jar prayer-test.jar`.
- Android build, live API and device notification delivery are not verified here. Bengali annual reminders and traditional auspicious-time calculations remain pending.

## v4.5.0 — Holiday list and automatic Qibla location
- Bundles 65 named entries for 2026 (including three national days, Sunday observances, sectional and local holidays, and a half-day). These are not 65 universal days off. Based on West Bengal Finance notification 4188-F(P2), 27 Nov 2025: https://wb.gov.in/pdf/Holiday-2026.pdf ; amendments 1814-F(P2), 2268-F(P2), 2291-F(P2), 3446-F(P2), 3473-F(P2), 3479-F(P2). Selected amendments only, not an exhaustive register of later orders. See https://par.wb.gov.in/holidaylist.php for official updates. Other years show fixed occasions and imported data, not a verified full holiday schedule.
- Holidays feed the existing yearly list, dashboard, daily panjika and calendar markers without replacing imported records. Holiday filter includes national days. 
- Qibla opens with a foreground-only Android location permission request on first use, accepts approximate or precise access, tries enabled location providers and a recent cached fix, times out after 25 seconds, and offers city or manual coordinates. Automatic coordinates are not persisted or uploaded by this app. Stops requests on leaving the page or pausing. No background location permission.
- WbHolidaysTest compiled and passed on JVM. Full Android build and GPS/sensor device tests not performed here.

## v4.6.0 — navigation and settings organization
- Compact home with six quick actions; grouped More and navigation drawer.
- Dedicated settings categories: calendar, appearance, notifications, Islamic and data/backup. Existing preference keys, holiday data, calculation engines and app ID are unchanged.
- Restore page/date after activity recreation; back from settings subpages returns to settings.
- Theme and panjika data management moved from calendar to settings.
- No new holiday or ceremony records; 2027 verified holidays still pending.

## v4.7.0 — theme gradients and Bengali annual events
- Theme-aware gradient header and selected calendar cells; separate Gregorian, Bengali and tithi typography, visible today outline, festival/personal markers. Avoids duplicate tithi calculation for the grid accessibility label.
- Reminder page: choose Gregorian reference date and calendar region; save birthday, anniversary or other annual event, retaining the chosen region and Bengali month/day. Recurrence follows built-in calendar (not imported overrides); skips years without the selected day, supports 2000–2050. Dashboard shows up to three upcoming Bengali annual events. Daily notification must be enabled and permitted. Existing Gregorian event keys remain unchanged.
- Personal JSON backup/restore includes new annual_bengali_ keys and retains existing keys on restore. No new permissions or dependencies.
- 2027 state holiday notification not verified as of 1 Dec 2026; existing 2026 data retained. Android build/device UI and notification tests pending.
- JVM smoke test: `tests/BengaliAnnualTest.kt` with BengaliAnnual, SolarCalendar, SolarTimes and AstroPanjika.

## v4.8.0 — Dashboard and widget polish
- Gradient today card with date, tithi and direct daily panjika navigation.
- Quick services before festival/reminder lists; grouped prayer card and branded navigation header.
- Daily panjika label/value rows and compact date/city actions.
- Rounded gradient widget, conditional refresh on date/region/city/import changes.
- Existing application ID, icon, storage keys and calculation methods retained. No additional holiday or auspicious-time dataset. Full Android build/device validation required.

## v4.9.0
Dashboard card visibility, widget detail switches, system/light/dark selector, selected-month panjika search. Default layout and existing preferences retained. Hidden widget details skip unnecessary astronomical calculations. No new holiday or astronomy accuracy data. Android build/device test required.

## v5.0.0 — Stability update
- Bounded streaming reads for JSON import (2 MB), backup restore (16 MB), and network responses. Oversized inputs are rejected before the full document is allocated.
- Personal restore validates new entries before committing, retains existing entries, and reschedules reminders on successful restore.
- Manual sync ignores superseded requests and results targeting an outdated URL; automatic sync does not report stale-source errors.
- Countdown and GPS callbacks are cleaned up on activity destruction; prayer network results avoid updating detached screens. Compass ignores invalid orientation readings.
- Preserve selected PDF export month across activity recreation. Widget number formatting handles negative values.
- Version code 50; GitHub Actions artifact name updated. No data migration, new permissions, holiday changes or new astronomy algorithm.
- Android APK compilation and on-device lifecycle/GPS/backup verification remain required.

## v5.1.0 — Geo Location Prayer Engine
- Independent, approximate India/IST solar calculation (1900–2100), using the selected latitude and longitude, not a city-name prayer API. Five calculation conventions and standard/Hanafi Asr. Parameters: https://praytime.info/docs/methods and https://praytimes.org/docs/manual-v2 . Umm al-Qura uses 90/120 minutes and the app's calculated/adjusted Hijri month.
- Bundled Hariektala, Birbhum approximate village-centre coordinates: 23.806938 N, 87.186849 E (https://tools.paintmaps.com/map-cropping/IN/4-890501089/samples). Not a surveyed address. Bundled nearby cities use the prior SolarTimes locations. Local search works offline for these names. Other Indian place names use Android Geocoder if available; user confirms a result before applying. No silent substitution for unresolved names. Manual coordinates and foreground GPS also supported. Location refresh when entering/resuming relevant screens, not continuous background tracking; prior manual selection remains until the user enables Auto GPS. GPS coordinates are stored locally for offline calculation and scheduled reminders; standard Android backup settings may apply. The coordinate validator is a bounding box, not an India boundary polygon.
- Display, Ramadan, countdown and notifications share the same calculation. Each time can be adjusted by +/-30 minutes for a selected coordinate area (rounded to 0.01 degrees). Corrections are zero by default; no hardcoded +2 minutes. Existing city-name caches remain in storage but are not used by the new engine. No migration of personal diary/events. Existing calculation method and Asr preferences retained.
- Optional use of prayer location in Panjika and Qibla; panjika city preference retained by default. Notifications remain best effort, not exact alarms. Local mosque timetable and actual observation take precedence. No elevation or local terrain correction. If a solar event cannot be calculated, no time is invented.
- GeoPrayerTest: 20,075 place/date/method checks for 2026 (11 bundled places × 365 days × 5 methods), location aliases, relative Hariektala/Suri differences, offsets, methods, invalid input and countdown. This is an internal calculation test, not independent mosque-timetable validation. Android build and GPS/Geocoder/device tests pending.

## v5.1.1 — Permanent APK signing
GitHub Actions now builds a signed release APK, validates its signature, and refuses to build if the permanent signing secrets are missing. Application ID remains com.mrvisiontech.banglacalendar, versionCode 52. All application data keys remain unchanged. Run `bash scripts/setup-signing.sh` once from your GitHub repository in Termux (requires gh authenticated, git, openjdk-17, openssl and coreutils). It stores the private key and random password outside the repository under ~/.mr-bangla-calendar-signing, and sets two GitHub repository secrets. It does not rotate already configured secrets. Back up both local files securely, never upload them to source control or chat. Future builds must use the same secrets. Old debug-signed installs can only be updated directly if signed by the original key; with a new key, export personal and imported panjika backups and note settings before a one-time uninstall/reinstall. Existing personal backup excludes most app settings. Full CI/device install and upgrade test required.

### v5.2.1
Adds English menu translation (partial, not full localization), language preference, additional Hindu mode visibility guards, and A4 prayer/Ramadan table PDF with three color themes. Existing signing configuration unchanged. Android build and device tests pending. Original icon retained.

## v5.2.3
Adaptive launcher icon, Android 13 themed icon resource, welcome dialog and additional settings translations. Full localization and Android device validation remain pending.

## v5.2.4
- Bengali ব glyph above MR in shared adaptive icon foreground.
- Version bump; signing and data unchanged.
- Android build and device verification pending.

## v5.2.6
- Prayer PDF weekday, Bengali digits, Ramadan day index, Friday highlight.
- Circular compass heading smoothing; About version corrected.
- Android build and device verification pending.

## v5.2.7
- Foreground GPS keeps the best available accuracy during a bounded 25-second lookup; fresh fixes within 50 m end the lookup early. Approximate location remains supported.
- Prevent prayer GPS callbacks from changing location after switching out of Muslim mode.
- Additional English labels, dynamic setting prefixes and generic PDF save status.
- Android build, PDF preview/print and full translation/device audit remain unverified.

## v5.2.8
Prayer and Ramadan PDF preview, Android print, PDF sharing via scoped FileProvider, save action. Updated CI artifact name. Android build/device testing pending; language translation remains partial.

### v5.2.9
Additional UI and notification translations, mode switch cancels visible prayer notification and invalidates pending search, PDF mode guard. Full Android build and device tests still required; translations are not exhaustive.

### v5.3.0
- Fix PDF preview button scope (previously referenced a render-local helper).
- Translate additional static dialogs and calendar labels; dynamic content may remain Bengali.
- Hide prayer location shortcut in Hindu mode.
- Pin AppCompat 1.7.0 for SDK 35 compatibility; preserve signing and application ID.
- Full Android build and device testing required.

### v5.3.1
- Fix Toast Context inside AlertDialog.Builder in choosePanjikaCity; preserve signing and application ID.

### v5.4.0
Six native dashboard presets plus original; choose Settings > Dashboard. Presets use live existing data, no mockup times. Existing preferences retained. Android build/device testing pending.

### v5.4.3
Offline native decorative hero artwork, with independent dashboard and Hijri toggles. Classic dashboard unchanged. Mosque motif restricted to Islamic mode; other styles use neutral landscape or stars. Android build/device verification pending.

### v5.4.4
Optional offline header artwork: automatic (season, time, fixed-date celebrations, calculated Ramadan/Eid), seasonal, time of day, landscape, mosque, night, Ramadan or original. Dashboard and Hijri choices persist separately; Classic dashboard remains unchanged. Auto artwork updates when the page is rendered; seasonal and clock bands are illustrative, not astronomical or official festival forecasts. Religious motifs are unavailable in Hindu mode.

### v5.4.5
Dashboard shortcut visibility, pinning, accessible up/down reorder, automatic/compact/medium/large sizes and reset. Changes are local preferences; all services remain available in More subject to calendar mode. Android build/device verification pending. Reorder uses buttons, not drag gestures.

### v5.4.6
Dashboard shortcut long-press drag reorder, live schematic preview, individual tile height, three local layout profile slots, subtle tile fade. Existing signing and application ID unchanged. Android build and touch testing required.

### v5.4.7
- Home edit mode and long-press shortcut customization (pin, hide, height, order).
- Time-based greeting and upcoming special-day countdown; existing prayer countdown now caches per date during a render and uses English labels/numbers when selected.
- Skip tile entrance animations on same-page refresh. Existing signing and preferences retained.
- Full Android compilation and device testing still required.

### v5.4.8
- Four global home widget modes: classic, compact, three dates and next prayer.
- Four background colors, translucent background, three text sizes; launcher resizing retained.
- Prayer countdown uses launcher Chronometer; next target refreshes on widget update (nominally 30 minutes), not immediately at prayer boundary. Islamic content requires Muslim mode. Existing widget settings and signing retained.

### v5.4.9
Custom daily reminder time, individual prayer filters, opt-in festival and calculated Islamic day reminders, lead days, notification icon and Android notification settings. Uses existing best-effort alarms; no exact alarm permission. Festival coverage follows bundled holiday data; no full future-year coverage.

### v5.5.0 — Stability and allocation cleanup
- Cache solar month starts without changing date calculations.
- Skip widget preference snapshots when no widget is installed.
- Avoid redundant countdown TextView updates and repeated profile preference snapshots.
- Reuse text paint in monthly calendar PDF drawing.
- Existing backup format, signing and application ID unchanged. No full Android build or device performance benchmark performed.
- Solar calendar JVM regression: 18,628 dates, 612 month boundaries, 612 ingress events, 12 PAC starts passed.

### v5.5.1 — Calendar and Panjika
Month/year picker, tithi start estimate, lunar illumination card and landscape monthly Panjika PDF. Existing backup unchanged.

### v5.5.2 — Astronomy Dashboard
- Panjika and navigation drawer open the astronomy page. Monthly day-by-day moon phase discs, sunrise/sunset chart, moonrise/moonset, day/night duration, estimated sunrise full/new moon tithi countdown, and Ekadashi date reminders.
- A4 landscape astronomy PDF in Bengali or English. Existing offline models (IST, 2000–2050); diagrams are schematic, not actual sky orientation. Sunrise tithi dates are not certified fasting dates. Reminders use existing daily notification time and fixed Gregorian dates. Backup and signing unchanged.
- JVM calculation tests: 365 daily rows, leap month, range and countdown. Android build and device tests pending.

### v5.5.3 — Smart Search & Date Tools
- Toolbar and Tools menu Smart Search: selected-month date, festival, tithi and nakshatra search; Hijri search only in Muslim mode. Direct ISO date lookup accepts Bengali digits. Search history (12) and favorite dates (100) stored locally.
- Reverse Bengali and Hijri conversion, age and birthday countdown, inclusive/exclusive date difference. February 29 birthdays use February 28 in non-leap years. Reverse Bengali conversion uses built-in regional calendar, not imported overrides. Hijri uses configured offset and calculated calendar.
- No changes to backup or signing. Search is monthly, not a full-text index; English search depends on available translations. Android build/device validation pending. JVM DateTools checks: 10 passed.

### v5.5.4 — Festival & Holiday Center
- Year/month filters, category filters, next festival countdown, date-specific favorites, annual PDF and daily reminder integration.
- Holiday coverage remains limited to the bundled 2026 state records, fixed dates and imported records; classification is based on Bengali keywords. Custom events use the existing reminder page. Backup and signing unchanged.

## v5.5.5
Local date-keyed prayer and Ramadan fasting checklists; monthly recorded prayer counts; future entries disabled. Existing live countdown, PDFs and signing retained. No new backup features. Android build/device testing pending.

## v5.5.6
Native circular next-prayer countdown (progress since last prayer), daily and monthly progress bars, synchronized Ramadan day grid, approximate last third of night and Ishraq (+20 minutes after sunrise), Android prayer notification channel sound settings, and prayer PDF grid refinements. Existing tracking preferences and release signing unchanged. Full Android build and device testing pending. Notification sound selection is through Android settings; no bundled adhan audio. Existing prayer adjustments affect the night estimate.

## v5.5.7
Offline tasbih, custom dhikr, seven-day local totals, Quranic supplications, Qibla distance and alignment feedback. Full Android build pending.

### v5.5.8 — Dua library and Tasbih
Eight Quranic supplications with verse references, Bengali approximate pronunciation, meanings, categories, search, favorites, per-dua PDF and text sharing, Arabic size preferences. Circular Tasbih progress with four accent options and monthly total (refresh by reopening screen). Existing count keys and signing configuration unchanged. JVM DuaLibrary test: six checks passed. Full Android build and device tests pending.

### v5.5.9 — Premium Calendar and Panjika UI
- Three calendar visual presets, cell height and font size preferences, Bengali season labels, festival cell highlights, selected date card.
- Daily Panjika schematic daylight arc (not measured solar altitude or moon trajectory).
- Monthly calendar PDF uses existing PDF palette and festival highlighting.
- Existing preferences and signing configuration retained. Android build/device validation pending.

### v5.6.0 — UI and stability release candidate
- Fixed declaration order for calendar helpers and zero-width buttons in vertical panels.
- Responsive outer spacing, consistent panel/button radii, navigation label wrapping.
- Save the actual preview PDF, retaining its theme and rendering; restore pending export path across recreation.
- Release PDF preview file descriptor on constructor failure and recycle failed-render bitmaps.
- Added missing PDF action translations. No backup changes; signing and package retained.
- Full Android build and physical device tests remain required.

### v5.6.1 — Build fix
- Fix monthly prayer analytics ProgressBar property shadowing reported by Kotlin compiler at MainActivity.kt:640.
- Preserve signing configuration and all existing features.
- Full Android build pending.

## v6.0.0 — stability candidate
- Keep countdown running for ring-only screens; invalidate prayer cache on location changes outside prayer pages.
- Register Qibla sensor only while visible and avoid duplicate registration; guard zero-size drawing.
- Explicitly block cleartext network traffic. Existing HTTPS sync and backup settings unchanged.
- Version code 87; existing signing configuration unchanged.
- Focused countdown test: 14 assertions passed. Android build/device benchmarks not run.

## v6.0.1 — resource efficiency candidate
- PDF preview bitmap bounded by screen width (480–1440 px) and 1600 px height, without changing exported PDF resolution.
- Foreground GPS requests use a one-second minimum interval; existing accuracy and timeout policy retained.
- Reuse existing geocoded place name when exact coordinates match; no new geocoder thread for that case.
- Skip unused Hijri conversion in classic/compact widgets.
- Lossless legacy PNG optimization if smaller; no resource removal or release shrinker enabled.
- Existing signing, package, preferences, backup unchanged. Full Android build, startup/RAM/battery/APK benchmarks pending.

## v6.0.2 — language and compact settings candidate
- Correct dashboard language preference lookup; localize selected settings labels and artwork status.
- Compact settings rows, preserve all actions and preference keys.
- Confirm exit from Home; preserve existing subpage back routing.
- Language helper tests and XML validation only; Android build/device checks pending.

## v6.0.3 — targeted security and release candidate
- Restrict preview export reads to canonical PDF files inside the app-owned PDF cache.
- Clean expired PDF cache files on activity creation after seven days, preserving a pending export path; no immediate deletion of recently shared documents.
- Suspend Qibla sensor when window loses focus, resume on focus when visible.
- Limit GitHub Actions token to repository contents read. Existing signing secrets, package, permissions and backup unchanged.
- No resource shrinker enabled; Android build, startup and APK size measurements pending.

## v6.0.4
Bounded 48-entry solar ingress and month-start LRU caches; widget snapshot uses the same IST date as widget rendering; PDF cache maintenance moved off the UI thread using application context. CI reports signed APK byte size. Existing signing, permissions, backup and data keys unchanged. Full Android build, device performance and UI audit pending.


## v6.0.5 UI accessibility
- Small screens (<360dp) or font scale >=1.3 use at most two dashboard columns; saved preferences remain unchanged.
- Dashboard tiles use minimum heights with wrap-content rows; bottom navigation adapts to text height.
- Respect system animation settings and remove per-tile entrance animations.
- Increase secondary settings text opacity in dark mode.
- No backup, signing or application ID changes. Android build and device tests pending.

## v6.0.6 notification quality
- Avoid scheduling wake-up alarms when system notifications are disabled or runtime notification permission is absent.
- Avoid scanning personal event preferences when daily notices are disabled.
- Existing inexact alarm timing, signing, application ID and backup settings retained.
- Android build and device testing pending. No resource shrinking enabled.


## v6.0.7 — Targeted language cleanup
- Added calendar, astronomy and About labels; localized About description and developer heading.
- Shared digit conversion helper preserves existing Bengali internal date format; English digit conversion tested but not applied globally.
- Version code 94; CI artifact updated. All existing resources, permissions, signing and storage retained.
- UI language test passed locally (15 assertions); XML validated. Android compilation, full localization and APK shrink/size benchmarks not performed. Backup upgrade skipped.

## v6.0.8 — Targeted PDF release quality fixes
- Restrict monthly calendar PDF cell text to cell width (63 points).
- Prevent duplicate preview save launches and handle launch failures.
- Close print output on cancellation or invalid selection, validate cache path again, stop copying when cancelled.
- Version code 95; CI artifact updated. No changes to permissions, signing, storage keys, backup or resources. Full Android compilation, device print testing, security/offline audit and APK size reduction not verified. Resource shrinker remains disabled.

## v6.1.1 — Navigation separation
Drawer: Home, All services, Settings and app controls. More: responsive service cards, no repeated Calendar/Panjika tabs or app settings. Islamic mode filtering and shortcut IDs preserved. Astronomy translation and dedicated icons added. No backup or signing changes. Full Android build/device test pending.
