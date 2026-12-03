# SpeakReady — UI/UX Design System

All design tokens are centralized in `app/src/main/java/com/example/ui/theme/DesignTokens.kt`, `Color.kt`, `Theme.kt`, and `Type.kt`. UI composables consume `MaterialTheme.colorScheme` and `SpeakReadySpacing`/`SpeakReadyRadii`/`SpeakReadyMotion` tokens rather than scattered magic numbers.

---

## 1. Color Palette & Theme Architecture

| Token | Hex | Role |
| --- | --- | --- |
| `MidnightIndigo` | `#191B3A` | Primary brand dark surface, gradient anchor, dark status/hero backdrop |
| `MidnightIndigoElevated` | `#27245E` | Hero gradient midpoint, elevated dark card container |
| `ElectricViolet` | `#7568F5` | Primary action accent, active focus states, brand highlight |
| `FreshMint` | `#55D6B0` | Secondary accent, progress/mastery indicators, positive streak highlights |
| `SoftBackground` | `#F6F6FB` | Light mode canvas background |
| `White` | `#FFFFFF` | Light mode elevated card surfaces & dark-surface foreground |

- **Dynamic Color Option:** Disabled by default (`useDynamicColor = false`) so SpeakReady maintains strong brand recognition; users can opt into Android 12+ Material You dynamic color in `SettingsScreen`.
- **Semantic Status Colors:** Defined in `Color.kt` (`SuccessGreen`, `AmberTertiary`, `AmberContainer`, `OnAmberContainer`, Material `error` / `errorContainer`).

---

## 2. Spacing, Radii, Elevation & Borders (`DesignTokens.kt`)

### Spacing Grid
- `xxs = 4.dp`, `xs = 6.dp`, `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 20.dp`, `xxl = 24.dp`
- Canonical layout tokens: `screenEdge = 16.dp`, `sectionGap = 16.dp`, `cardPadding = 16.dp`, `maxContentWidth = 840.dp`

### Shapes & Radii
- `buttonShape = RoundedCornerShape(14.dp)`
- `cardShape = RoundedCornerShape(18.dp)`
- `heroShape = RoundedCornerShape(24.dp)`
- `chipShape = RoundedCornerShape(12.dp)`
- `pill = 50.dp`

### Elevation & Borders
- `SpeakReadyElevation`: `flat = 0.dp`, `subtle = 1.dp`, `card = 2.dp`, `pressed = 4.dp`, `modal = 6.dp`
- `SpeakReadyBorders`: `hairline = 1.dp`, `focused = 1.5.dp`, `selected = 2.dp`

---

## 3. Motion & Reduced-Motion Support (`SpeakReadyMotion`)

| Spec | Normal Duration | `reducedMotion = true` | Easing |
| --- | --- | --- | --- |
| `fastSpec` | `150 ms` | `0 ms` | `FastOutSlowInEasing` |
| `standardSpec` | `260 ms` | `0 ms` | `FastOutSlowInEasing` |
| `progressSpec` | `650 ms` | `0 ms` | `CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)` |

- Interactive cards (`SpeakReadyCard`) animate press scale (`0.985f`) and elevation feedback cleanly when clickable, snapping immediately when `reducedMotion = true`.
- `NavHost` screen transitions fade/slide smoothly and collapse to instant/minimal transitions when `reducedMotion = true`.
- `MilestoneCelebrationOverlay` disables animated confetti particles when `reducedMotion = true`.

---

## 4. Reusable Component Library (`CommonComponents.kt`, `GamificationComponents.kt`)

- `SpeakReadyBrandLogo`: Vector mark (`ic_speakready_mark`) + typographic wordmark + localized tagline (`brand_tagline`).
- `SpeakReadyCard`: Standard elevated/bordered card container with optional press animation and `minimumInteractiveComponentSize` compliance.
- `LoadingStateCard`: Accessible progress indicator + contextual loading copy.
- `EmptyStateCard`: Brand illustration (`ic_empty_state`), clear explanation, and optional primary recovery CTA.
- `ErrorStateCard`: High-contrast `errorContainer` banner with icon, message, and `"Retry"` CTA.
- `SpeakReadyConfirmationDialog`: Material 3 modal dialog supporting normal and destructive (`error` tint) confirmations.
- `GlobalEnglishComparisonCard`: Side-by-side US vs UK spelling, IPA pronunciation, and neutral global usage guidance.
- `SpeechInputPanel`: Live mic toggle, `RECORD_AUDIO` runtime permission prompt, RMS waveform bars, and typed fallback input.

---

## 5. Adaptive & Accessibility Standards

- **Adaptive Navigation:** Compact screens render bottom `NavigationBar`; medium/expanded screens (`widthDp >= 600` or tablet layouts) switch cleanly to `NavigationRail` + constrained `maxContentWidth = 840.dp` content columns.
- **Touch Targets & Typography:** Interactive controls meet `>= 48.dp` touch target minimums (`minimumInteractiveComponentSize()`), and screens use scrollable containers verified at `fontScale = 1.5f`.
- **Content Descriptions & Semantics:** All functional buttons, icons, and logos expose non-null localized `contentDescription` strings (`cd_brand_logo`, `cd_mic_start`, `cd_tts_listen`, etc.).
