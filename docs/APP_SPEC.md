# KitSheet (`kit-sheet`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #69 of 150 (Wave 3 · Position #9/30)
- **Package ID:** `com.northfield.kitsheet`
- **Google Play Title (`<= 30` chars):** `KitSheet: Gear & Call Sheet`
- **Cluster & Pillar:** `A5` — Independent Logistics, Events, Hospitality, Rental & Service Solopreneurs (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `kit-sheet-mjbgx`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `kit-sheet`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kit-sheet`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Track every serial in your cases and nail your day-rate OT.
- **Competitor Gap Verified:** Indie film, photo, and AV crew complain that StudioBinder and SetHero charge heavy recurring enterprise SaaS fees for sporadic shoot days, while generic checklist apps gate cloud backup/unlimited lists behind subscriptions and lack serial-number insurance manifests and OT/kit-fee day-rate math.
- **Primary ASO Keyword:** `camera gear checklist app`
- **Secondary ASO Keywords:** `indie film call sheet maker`, `av production day rate calc`, `pelican case serial inventory`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Collapsible Case-Tree & Call-Sheet Drawer (nested hard-case manifest drawers with quick-swipe check-in/out + slide-up day-rate/OT & call-sheet builder)**
- **Design Archetype:** Pelican Case Slate Console — gaffer-tape matte obsidian, camera-mark safety yellow, and slate-blue timecode badges
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F1F3F5` · Dark Surface: `#0D0F12`
  - Primary Accent: `#E6B800` · Secondary Accent: `#3B82F6`
- **Typography Pairing:** Barlow Condensed Bold (case labels & timecodes) + Inter Medium (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Nested Hard-Case Loadout Meter with wrap-out missing-item redline alert and real-time 10hr/12hr OT timeline scrubber
- **Native Android Superpower:** Quick Settings Tile for Wrap-Check Mode + CameraX instant serial/asset-tag scan during dark studio load-outs
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Production Day-Rate & Case Manifest Engine: models standard 10hr/12hr union/non-union day-rate tiers with automatic 1.5x (hrs 9-10) and 2.0x (hrs 11+) overtime multipliers, meal-penalty increments, and owned-gear kit-fee percentages; tracks nested hard-case weight_lbs, replacement_value_usd, and load-in vs. wrap-out serial verification states.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline nested Pelican-case gear checklist with serial numbers & replacement values (zero login, zero ads)
- CameraX barcode/serial scan or tap-to-verify load-in & wrap-out case status
- 10hr/12hr Day-Rate, 1.5x/2x Overtime & Kit-Fee calculator for active shoot days
- Instant 1-page plain-text & CSV gear manifest / call-sheet share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`kitsheet_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`kitsheet_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`kitsheet_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash producer brief-to-call-sheet extractor & case-photo gear audit
- Multi-device AC/assistant gear-check sync & insurance backup via Google Sign-In & Cloud Firestore
- Production-grade PDF Insurance Gear Carnet Manifest & Branded 1-Page Crew Call Sheet + Invoice PDF
- Unlimited multi-shoot history, rental-house sub-rental margin tracker & custom OT rule presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gear Serial OCR & Agency Call-Sheet Structurer (gemini-2.5-flash): reads photographed Pelican case contents or producer email briefs to auto-populate gear serial manifests, wrap checklists, and formatted call-sheet schedules.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`pelican_cases`, `gear_items`, `shoot_call_sheets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-verify-pelican-case-loadout.yaml`
- `.maestro/02-calculate-overtime-day-rate.yaml`
- `.maestro/03-build-shoot-call-sheet.yaml`
