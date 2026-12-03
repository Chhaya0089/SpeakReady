# SpeakReady — Brand Asset Guide

## 1. Visual Identity Direction

SpeakReady's visual identity communicates approachable voice confidence and career growth without generic speech-bubble clichés:
- **Mark Concept:** A crisp rising voice waveform / vocal crest balanced with a forward conversation bracket, set against a deep `MidnightIndigo` (`#191B3A`) backdrop with `ElectricViolet` (`#7568F5`) and `FreshMint` (`#55D6B0`) gradients.
- **Usage Rule:** No `.svg` files are stored in `app/src/main/res/`. All SVGs remain in `/docs/brand_assets/` as design sources; compiled Android builds use XML `VectorDrawable`s, adaptive icon layers, mipmap PNGs, and optimized WebP drawables.

---

## 2. Source Asset Inventory (`/docs/brand_assets/`)

| File | Purpose |
| --- | --- |
| `speakready_logo_horizontal_light.svg` | Horizontal lockup for light surfaces |
| `speakready_logo_horizontal_dark.svg` | Horizontal lockup for dark surfaces |
| `speakready_logo_transparent.svg` | Transparent mark/wordmark lockup |
| `speakready_mark_square.svg` | Square icon mark (`#191B3A` container + gradient emblem) |
| `speakready_mark_monochrome.svg` | Single-color Android themed icon geometry |
| `speakready_social_mark.svg` | Social & share preview mark |
| `speakready_icon_512.png` | 512x512 high-resolution Play Store icon export |
| `speakready_feature_graphic.svg` / `.png` / `.webp` | 1024x500 Play Store / hero promo graphic |

---

## 3. Packaged Android Drawable & Mipmap Resources

### Adaptive Launcher Icons (`app/src/main/res/`)
- `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` referencing:
  - `@drawable/ic_launcher_background` (midnight indigo gradient vector)
  - `@drawable/ic_launcher_foreground` (clean dual-tone waveform emblem within safe zone)
  - `@drawable/ic_launcher_monochrome` (Android 13+ themed icon monochrome layer)
- Legacy & fallback PNGs (`ic_launcher.png`, `ic_launcher_round.png`) across `mipmap-mdpi`, `mipmap-hdpi`, `mipmap-xhdpi`, `mipmap-xxhdpi`, `mipmap-xxxhdpi`.

### In-App Vector & WebP Drawables (`app/src/main/res/drawable/`)
- `ic_speakready_mark.xml` — Primary in-app brand badge (header, splash, onboarding)
- `ic_speakready_mark_mono.xml` — Monochrome vector mark variant
- `ic_speakready_splash.xml` — Branded splash center emblem (`values/themes.xml` & `values-night/themes.xml`)
- `ic_empty_state.xml` — Clean illustration for `EmptyStateCard`
- `ic_milestone_trophy.xml` — Achievement & Boss completion crest
- `img_onboarding_hero.webp` — Optimized hero illustration for `OnboardingScreen`
- `img_feature_graphic.webp` — Optimized banner graphic for promo/feature highlights
