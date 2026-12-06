# SpeakReady — Google Play Store Launch Plan

**Last Updated:** 2026-12-05  
**Application ID:** `com.aistudio.speakready.kvnxmq` (`versionName = 1.0.0`, `versionCode = 1`, `targetSdk = 36` — compliant with Android 16 / API 36 mandate)  
**Launch Readiness Status:** **DRAFT / PRE-SUBMISSION** (Visual assets & copy ready; live screenshots, production support email/privacy URL, signed AAB, production AdMob IDs, and physical device QA pending).

---

## 1. App Title Options (Max 30 Characters — Play Policy Compliant)

| Option | Character Count | Positioning | Evaluation |
| --- | --- | --- | --- |
| **`SpeakReady: Learn Languages`** | **27 / 30** | Multilingual platform first, keeps SpeakReady brand | **RECOMMENDED:** Clear, honest, broad multilingual search appeal without buzzwords or truncation. |
| `SpeakReady: Speak & Learn` | 25 / 30 | Speaking-first action focus | Good short alternative; slightly narrower keyword coverage. |
| `SpeakReady: English & Studio` | 28 / 30 | Emphasizes deep English + 4 studios | Strong if primary launch audience is English + interview learners in India. |
| `SpeakReady: Language Practice` | 29 / 30 | Descriptive utility framing | Clear, though close to 30-char limit. |

---

## 2. Store Listing Copy (Honest, Zero Buzzwords)

### English (`en-IN` / `en-US` / `en-GB`)
- **App Name (27/30):** `SpeakReady: Learn Languages`
- **Short Description (78/80):** `Practise speaking, reading, writing & listening offline across 10 languages.`
- **Full Description (within 4,000-char limit):**

> Build a steady, calm daily language habit in 10 minutes a day with **SpeakReady**—offline-first, beginner-friendly, and free to start without creating an account.
>
> **Deep English Course (`Pre-A1` to `C2`) + Multilingual Starter Packs:**
> - **Full English Curriculum (`en-IN`, `en-US`, `en-GB`):** 65 micro-lessons from absolute beginner sounds (`Pre-A1`) to advanced workplace communication (`C2`), 312 spaced-review vocabulary words, 9 grammar modules, 30-day challenge, 7 workplace roleplays, and 52 job-interview practice questions.
> - **Starter Studio Packs (7 Additional Languages):** Practise Spanish, Japanese, French, German, Hindi, Gujarati, and RTL Arabic with guided reading, handwriting/keyboard writing, listening drills, speaking prompts, and offline translation packs.
>
> **Four Interactive Learning Studios & Everyday Tools:**
> - **Speaking Studio:** Practise aloud with your microphone (`Ordered Word Coverage` transcript check) or switch to typing anytime.
> - **Reading Studio:** Read original scripts with optional romanization, tap-to-reveal native explanations (`English`, `हिन्दी`, `ગુજરાતી`), audio playback, and save glossary words for review.
> - **Writing Studio:** Draw strokes on canvas with optional Google ML Kit Digital Ink Recognition or use your keyboard, and save drafts automatically.
> - **Listening Studio:** Adjustable-speed device voice drills (`0.75x`–`1.2x`), transcripts, and missing-word exercises.
> - **Live Translator & Practice Arcade:** Translate offline once packs are downloaded, play curriculum-linked Word Match, Sentence Builder, and Listen & Pick rounds, and review daily goals without streak shaming.
> - **Optional AI Teacher:** Explicit opt-in coaching powered by Firebase AI Logic when you want contextual grammar or conversation guidance (`15` turns/day cap).
>
> *Transparency note: SpeakReady uses transcript word matching rather than acoustic phoneme grading, relies on installed device Text-to-Speech/Speech Recognition engines, and provides self-study practice estimates—not official CEFR certification.*

### Localized Store Copy Notes (`hi-IN` & `gu-IN`)
- **Hindi (`hi-IN`):** `SpeakReady: भाषा व अंग्रेज़ी सीखें` *(short: `10 भाषाओं में बोलना, पढ़ना, लिखना और सुनना ऑफलाइन अभ्यास करें।` — 64 chars)* — mirrors exact English capabilities (Pre-A1–C2 English course + 7 Starter Studio Packs, Hindi/Gujarati UI & explanations, ML Kit offline translation/ink, no account required).
- **Gujarati (`gu-IN`):** `SpeakReady: ભાષા અને અંગ્રેજી` *(short: `10 ભાષાઓમાં બોલવું, વાંચવું, લખવું અને સાંભળવું ઓફલાઇન શીખો.` — 67 chars)* — matches actual `gu` interface & explanation coverage.

---

## 3. Visual Assets & Live Screenshot Capture Plan

| Asset | Source / Output Path | Requirement | Status |
| --- | --- | --- | --- |
| **App Icon (512×512 PNG)** | `docs/brand_assets/speakready_icon_512.png` + `mipmap-anydpi-v26/ic_launcher.xml` (`<monochrome>`) | 512×512 PNG, transparent-safe adaptive foreground, zero tiny text or promo badges | **Ready in repo** |
| **Feature Graphic (1024×500)** | `docs/brand_assets/speakready_feature_graphic.png` / `.webp` | 1024×500 PNG/JPG aligned with `#191B3A` / `#7568F5` / `#55D6B0` palette | **Ready in repo** |
| **Phone Screenshots (4–8 live captures)** | Capture from physical Android device / emulator (`1080×2400` or `1080×1920`) | Must use real running screens (no fictional mockups): (1) Beginner Home Dashboard, (2) 4-Step Onboarding / Target Language Coverage, (3) Speaking Studio & Honest Coverage, (4) Guided Reading + Save Word, (5) Writing Canvas (ML Kit Ink), (6) Live Translator Offline, (7) Practice Arcade Round, (8) AI Teacher (Beginner Starter Prompts) & Progress. | **PENDING LIVE CAPTURE** |
| **Preview Video (15–30s optional)** | Record on physical device | Open app -> choose language -> start first lesson -> listen/speak -> view progress. | **PENDING LIVE CAPTURE** |

---

## 4. Privacy, Data Safety & Pre-Submission Checklist

- [ ] **Replace placeholder support email & privacy URL:** Replace `support@speakready-app.example` in `ProfileAndSettingsScreens.kt` and Play Console with verified developer contact email and live hosted Privacy Policy URL.
- [ ] **Upload signed Release AAB (`bundleRelease`):** Build with real `my-upload-key.jks`, `STORE_PASSWORD`, `KEY_PASSWORD`.
- [ ] **Production AdMob IDs (`ADMOB_IS_TEST_CONFIG == false`):** Verify live AdMob IDs and UMP Consent behavior before release; Data Safety declaration must reflect Advertising ID / approximate IP / diagnostics when ads are enabled.
- [ ] **Verify Data Safety AI & ML Kit disclosures:** Accurately declare optional user-consented prompts transmitted to Firebase AI Logic (`speakready_ai_history_db` local storage excluded from Android backup + one-tap deletion), and on-device ML Kit downloads.
- [ ] **Target Audience & Content Rating:** Declared for adults `18+` (no children's data collection).
- [ ] **Complete `docs/ANDROID_DEVICE_QA.md` sign-off** on real Android 10–16 devices.
