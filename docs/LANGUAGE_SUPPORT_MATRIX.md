# SpeakReady — Language Support & Capability Matrix

**Last Verified:** 2026-12-05 (defined in `com.example.models.LanguageCatalog`)  
*See [`/docs/LANGUAGE_CAPABILITY_MATRIX.md`](LANGUAGE_CAPABILITY_MATRIX.md) for the full `CurriculumCoverageLevel` (`FULL_A0_C2` vs `STARTER_PACK`) breakdown, UI localization status, and future candidate roadmap.*

| Language | ID / BCP-47 | Script & Direction | Core Reading / Writing / Listening / Speaking Studios | ML Kit Translation (`17.0.3`) | ML Kit Digital Ink (`19.0.0`) | Device TTS & STT | Phoneme-Level Pronunciation Score |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **English (India)** | `en-IN` | `Latn` (LTR) | Full 65-lesson `Pre-A1..C2` + 312 vocab + 52 interview Qs + all studios | Bundled / Downloadable (`en`) | Model Download Needed (`en`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **English (US)** | `en-US` | `Latn` (LTR) | Full `Pre-A1..C2` + all studios | Bundled / Downloadable (`en`) | Model Download Needed (`en`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **English (UK)** | `en-GB` | `Latn` (LTR) | Full `Pre-A1..C2` + all studios | Bundled / Downloadable (`en`) | Model Download Needed (`en`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Spanish** | `es-ES` | `Latn` (LTR) | Pre-A1..B1 Studio Packs + AI Teacher | Model Download Needed (`es`) | Model Download Needed (`es`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Japanese** | `ja-JP` | `Jpan` (LTR) | Pre-A1..A2 Studio Packs + CJK LCS + AI Teacher | Model Download Needed (`ja`) | Model Download Needed (`ja`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **French** | `fr-FR` | `Latn` (LTR) | Pre-A1..B1 Studio Packs + AI Teacher | Model Download Needed (`fr`) | Model Download Needed (`fr`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **German** | `de-DE` | `Latn` (LTR) | Pre-A1..B1 Studio Packs + AI Teacher | Model Download Needed (`de`) | Model Download Needed (`de`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Hindi** | `hi-IN` | `Deva` (LTR) | Pre-A1..B1 Studio Packs + Devanagari LCS + AI Teacher | Model Download Needed (`hi`) | Model Download Needed (`hi`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Gujarati** | `gu-IN` | `Gujr` (LTR) | Pre-A1..A2 Studio Packs + Gujarati LCS + AI Teacher | Model Download Needed (`gu`) | Model Download Needed (`gu`) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Arabic** | `ar-SA` | `Arab` (**RTL**) | Pre-A1..A2 RTL Studio Packs + Arabic LCS + AI Teacher | Model Download Needed (`ar`) | Model Download Needed (`ar`) | Device Dependent | **Unsupported** (Transcript LCS only) |

> **Device-Dependent Caveat:** Android `TextToSpeech` and `SpeechRecognizer` availability for each language depends on installed OEM/Google speech packs on the user's physical device. Hardware verification on physical devices remains pending (`NOT RUN` in headless container).
