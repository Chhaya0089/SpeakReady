# SpeakReady – Google Play Store Submission Pack

> **Historical / Earlier Draft (Superseded by [`/play_store/GOOGLE_PLAY_LAUNCH_PLAN.md`](GOOGLE_PLAY_LAUNCH_PLAN.md)):** Keep this file only as historical English/Interview listing notes; use `GOOGLE_PLAY_LAUNCH_PLAN.md` for the current multilingual (`SpeakReady: Learn Languages`, 27/30 chars) store copy, screenshot sequence, and release checklist.

## 1. Store Listing – English (en-IN / en-US)
- **App Name (<= 30 chars):** `SpeakReady: English & Job Prep` (30 chars)
- **Short Description (<= 80 chars):** `Practise spoken English, job interviews, vocabulary & grammar in 10 mins daily.` (79 chars)
- **Full Description:**
SpeakReady helps college graduates, job seekers, freshers, customer service staff, and working professionals practise everyday and workplace English in a structured 10-minute daily routine.

**What You Get Inside SpeakReady:**
- **65+ Structured Micro-Lessons (`Pre-A1`–`C2`)** across 6 tracks: English Foundations & Basics (including Pre-A1 literacy/sounds), Daily Conversation, Job Interview English, Workplace English, Customer Service & Sales, and Advanced Communication.
- **Hindi & Gujarati Explanations:** Clear translations and simple explanations alongside English examples so concepts click faster.
- **Speaking Practice Studio:** Tap the microphone to practise aloud with speech-to-text ordered word coverage, listen with adjustable playback speeds (0.75x to 1.2x), or use instant typing mode anytime.
- **Job Interview Simulator (50+ Questions):** Practise HR, Fresher, Technical Communication, Customer Service, Sales, and Management interviews with model answers and transparent 5-indicator self-study feedback.
- **Workplace Roleplay:** Step-by-step office scenarios including requesting leave, team meetings, asking for help, and handling customer complaints.
- **310+ Vocabulary Builder (`Pre-A1`–`C2`):** Organized across Everyday, Business, Interview, Office, and Professional categories with favourites and SM-2 spaced recall scheduling.
- **Grammar & Multi-Format Quizzes:** 9 core grammar topics with fill-in-the-blanks, sentence arrangement, and mistake-correction quizzes.
- **30-Day English Challenge:** Daily unlocked activities, streaks, and completion badges—no paywall required.
- **Offline-First & Private:** Core lessons, vocabulary, and progress history stay stored locally on your device. No mandatory account creation.

*Note: Automated speaking coverage and interview self-study indicators are practice tools only and do not represent official CEFR certification or pronunciation grading.*

- **Search Keywords:** spoken english practice, english speaking app, job interview preparation, english hindi gujarati learning, workplace english, daily english vocabulary, english grammar quiz

---

## 2. Store Listing – Hindi (hi-IN)
- **App Name (<= 30 chars):** `SpeakReady: अंग्रेज़ी अभ्यास`
- **Short Description (<= 80 chars):** `रोज़ 10 मिनट में अंग्रेज़ी बोलना, इंटरव्यू और ऑफिस संवाद का अभ्यास करें।`
- **Full Description:**
SpeakReady कॉलेज छात्रों, फ्रेशर्स, नौकरी की तलाश कर रहे युवाओं और कार्यरत पेशेवरों के लिए रोज़ाना 10 मिनट का व्यावहारिक अंग्रेज़ी अभ्यास ऐप है।

- 65+ पाठ (Pre-A1 शुरुआती स्तर से C2 तक: बेसिक्स, दैनिक बातचीत, जॉब इंटरव्यू, ऑफिस, कस्टमर केयर और एडवांस)
- हिन्दी और गुजराती में सरल अर्थ व व्याख्या
- बोलकर या टाइप करके अभ्यास (Text-to-Speech व Speech Recognition सहित)
- 50+ इंटरव्यू प्रश्न, उदाहरण उत्तर और अभ्यास सुझाव
- 310+ उपयोगी शब्द, 9 व्याकरण मॉड्यूल और 30-दिन का चैलेंज
- बिना लॉगिन के ऑफलाइन उपयोग

---

## 3. Visual Assets Checklist
- **Adaptive App Icon:** `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` + PNG fallbacks in `mipmap-{mdpi..xxxhdpi}/`
- **Feature Graphic Source:** `app/src/main/res/drawable/img_feature_graphic.webp` (export high-res `/docs/brand_assets/speakready_feature_graphic.png` at 1024x500 before uploading to Play Console)
- **Onboarding Hero Art:** `app/src/main/res/drawable/img_onboarding_hero.webp`
- **Phone Screenshots:** Capture 4–8 live screenshots from a real device / streaming emulator showing Home Dashboard, Learning Journey Map, Speaking Studio, Interview Simulator, and Progress Analytics before submission.

---

## 4. Target Audience, Content Rating & Data Safety Checklist
- **Target Audience:** Adults aged **18 and above** (not directed at children).
- **Content Rating Questionnaire:** Educational utility; no violence, no gambling, no user-generated public social feed, contains ads (Google AdMob) and optional user-initiated AI coaching.
- **Permissions Used (Least-Privilege):**
  - `INTERNET` & `ACCESS_NETWORK_STATE`: AdMob SDK, UMP consent, & optional user-consented Firebase AI Logic.
  - `RECORD_AUDIO`: Runtime-requested ONLY when user taps Mic for speaking practice; raw audio is never permanently saved.
  - `POST_NOTIFICATIONS`: Runtime-requested ONLY when user enables optional daily reminders.
- **Data Safety Declaration Checklist (verify against final live SDKs before Play Console submission):**
  - App-local Room database (`speakready_database`) & DataStore (`speakready_settings.preferences_pb`) stay on-device (covered by standard Android backup whitelist); user can clear via Settings -> Clear Local Learning Data.
  - Optional AI Conversation Companion (`AiHistoryDatabase`) is disabled by default, requires explicit opt-in consent, excludes conversation history from Android Auto Backup, and supports independent one-tap deletion.
  - Google Mobile Ads SDK (when configured with live AdMob IDs): collects Advertising ID / device identifiers, IP-derived approximate location, and ad interaction diagnostics for ad delivery & measurement.
  - UMP Consent SDK manages GDPR/EEA privacy choices.
- **Support Contact Placeholder:** Replace `support@speakready-app.example` in `ProfileAndSettingsScreens.kt` and Play Console with your verified developer support email and hosted Privacy Policy URL.
