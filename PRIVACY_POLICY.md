# Privacy Policy — KitSheet

**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Package:** `com.northfield.kitsheet`  
**Effective Date:** December 28, 2026

## 1. Offline-First Storage
KitSheet stores your Pelican case inventories, gear serial numbers, day-rate presets, and shoot call sheets locally on your device using Android Room and DataStore. No account or sign-in is required to use core features.

## 2. Camera Permission
`android.permission.CAMERA` is used exclusively when you open the in-app Serial & Case Scanner to photograph gear labels or case contents. Photos are never uploaded unless you explicitly trigger Gemini AI analysis in Pro mode.

## 3. Optional Cloud Sync & Gemini AI (Pro)
If you choose to sign in with Google in Pro Settings, your data is authenticated via Firebase Identity Platform (`kit-sheet-mjbgx`) and synced solely to your private user record in Cloud Firestore (`kit-sheet`). When using Gemini AI brief or case-photo extraction, submitted text or images are processed through Firebase AI Logic (`gemini-2.5-flash`) solely to return structured call-sheet or serial data.

## 4. Purchases & Advertising
In-app subscriptions and lifetime unlocks are processed securely through Google Play Billing. KitSheet contains **zero third-party ad SDKs** and **zero behavioral tracking**.

## 5. Contact & Data Deletion
To request deletion of optional cloud-synced records or ask privacy questions, email `maanindersinghsidhu@gmail.com`.
