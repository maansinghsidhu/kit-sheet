# KitSheet — Design Identity (`com.northfield.kitsheet`)

## 1. Visual Archetype
**Pelican Case Slate Console** *(Tactile Instrument + Darkroom Studio)*
Built for working directors of photography, 1st ACs, gaffers, audio mixers, and owner-operators loading gear at 04:30 AM in dimly lit stages and wrapping out at midnight. The interface mirrors machined anodized slate, gaffer-tape matte obsidian, camera-mark safety yellow, and slate-blue timecode badges—never generic consumer white or purple Material templates.

## 2. Verified Color System (`>= 4.5:1` WCAG Contrast)
- **Dark Surface (Primary Field Mode):** `#0D0F12` (Matte Obsidian) · Elevated Case Deck: `#161A20` · Nested Tray: `#1E242D`
- **Light Surface (Daylight Call-Sheet Mode):** `#F1F3F5` (Cool Slate Paper) · Elevated Case Card: `#FFFFFF` · Nested Tray: `#E5E9F0`
- **Primary Accent:** `#E6B800` (Camera-Mark Safety Yellow) with `#0D0F12` high-contrast ink (`11.2:1` contrast) for primary CTAs and active timeline spans; on Light surfaces, text/icon accents use darkened `#7A5C00` (`5.3:1` on `#F1F3F5`).
- **Secondary Accent:** `#3B82F6` (Darkroom Slate-Blue Timecode) / `#1D4ED8` on Light (`5.9:1` on `#F1F3F5`).
- **Semantic Status:**
  - Verified Load-In / Wrap-Out: `#10B981` (Dark) / `#047857` (Light)
  - Wrap-Out Missing-Item Redline Alert: `#EF4444` (Dark) / `#B91C1C` (Light)
- **Material You Dynamic Color:** Optional toggle in Settings (OFF by default so KitSheet's signature Pelican Case Slate Console palette anchors every screen and Store screenshot).

## 3. Typography & Numeric Discipline
- **Display / Case Labels / Timecodes:** `Barlow Condensed` Bold / SemiBold (`res/font/barlow_condensed_bold.ttf`, `barlow_condensed_semibold.ttf`) — compact, high-impact tape-label proportions for Pelican case headers, serial codes, and timecodes.
- **Body / Specs / Financial Breakdown:** `Inter` Regular / Medium / SemiBold (`res/font/inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`).
- **Tabular Numerals (`fontFeatureSettings = "tnum"`):** Applied strictly to all serial counts, case weights (`lbs`), replacement values (`$`), hours scrubbed, OT multipliers (`1.5x` / `2.0x`), and day-rate currency totals.
- **Font Scaling Resilience:** Tested up to `150%` `fontScale` with `heightIn(min = 48.dp)`, flexible `FlowRow`/wrapped badges, and scrollable containers so zero text clips or overlaps.

## 4. Bespoke UX Navigation & Signature Canvas Control
- **Navigation Paradigm:** **Collapsible Case-Tree & Call-Sheet Drawer**
  - Expandable/collapsible nested hard-case manifest drawers (parent Pelican cases + nested sub-compartment foam trays) with **quick-swipe check-in/out** (`Load-In` vs. `Wrap-Out`) and instant tap-to-verify serial toggles.
  - **Slide-Up Day-Rate/OT & Call-Sheet Builder Dock/Drawer** (`Cases` workspace + persistent expandable bottom dock & modal builder sheets for `Day-Rate & OT`, `Call Sheet`, `CameraX Serial/Brief Scanner`, and `Pro & Cloud Sync`).
- **Signature Compose `Canvas` Engine (`LoadoutAndOtConsoleCanvas`):**
  - Dual-instrument telemetry canvas combining:
    1. **Nested Hard-Case Loadout Meter**: Segmented case progress bars, total kit weight (`lbs`) & replacement value (`$`), and pulsing **Wrap-Out Missing-Item Redline Alert** whenever Wrap-Check Mode detects unverified serials.
    2. **Interactive 10hr / 12hr OT Timeline Scrubber**: Touch-draggable horizontal timecode ruler (`0.0h` to `18.0h` in `0.25h` snaps) color-coding Base hours, `1.5x` OT (hrs 9–10), `2.0x` Double-Time (hrs 11+), and meal-penalty intervals in real time.

## 5. Native Android Superpowers
1. **Quick Settings Tile (`WrapCheckTileService`)**: One-tap Wrap-Check Mode toggle directly from the Android shade during dark studio wrap-outs, syncing state with KitSheet via DataStore.
2. **CameraX Instant Serial & Case Scanner (`SerialScannerSheet`)**: Live CameraX `PreviewView` with dark-studio **Torch** toggle and `ImageCapture`, feeding Gemini 2.5 Flash OCR (or instant manual serial confirmation fallback) without blocking on absent emulator cameras.
3. **Jetpack Glance Home Screen Widget (`KitSheetGlanceWidget`)**: Theme-aware widget showing active shoot title, verified case item ratio, Wrap-Check status, and current day-rate total.
4. **App Shortcuts (`shortcuts.xml`)**: Direct launch into Wrap-Check Mode, OT Calculator, and Call-Sheet Builder.
