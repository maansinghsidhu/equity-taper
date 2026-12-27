# EquityTaper Privacy Policy

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`89 Queens Head Road, Birmingham, UK`)  
**Contact:** `maanindersinghsidhu@gmail.com`

## 1. Core Privacy Architecture (Offline-First)
EquityTaper is engineered as an **offline-first mortgage amortization, curtailment, and refinance breakeven workbench**. Core financial calculations, amortization schedules, lump-sum recasts, PMI drop-off projections, CSV exports, and branded PDF reports execute **100% locally on your device**.

- We do **not** require account creation or bank credentials to use EquityTaper.
- All mortgage profiles, lump-sum events, and refinance scenarios are stored privately on your device inside an encrypted local Room database and Jetpack DataStore preferences.
- Unencrypted Android Auto Backup excludes your local Room mortgage database.

## 2. Optional Cloud Features & Third-Party Services
Network requests occur **only** when you explicitly invoke an optional online feature:

1. **Optional Multi-Device Cloud Sync (Pro):** If you choose to sign in with Google Credential Manager (`Google Sign-In`) and tap **Sync Cloud**, EquityTaper authenticates via an isolated Firebase Identity Platform tenant (`equity-taper-56ejh`) and stores your encrypted user-scoped mortgage JSON document inside our named Cloud Firestore database (`equity-taper`). Only your authenticated account can read or delete your tenant-isolated records.
2. **Optional Gemini 2.5 Flash Closing Disclosure Parser (Pro):** If you tap **Extract Terms** or **Pick Photo**, the text or selected image is transmitted over TLS via Firebase AI Logic to Google's Gemini 2.5 Flash model solely to parse structured principal, APR, escrow, PMI, origination, and closing-cost figures back to your device.
3. **Google Play Billing:** In-app subscriptions (`equitytaper_pro_monthly`, `equitytaper_pro_yearly`) and lifetime unlock (`equitytaper_pro_lifetime`) are processed strictly by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 3. Zero Ads & Zero Behavioral Tracking
EquityTaper contains **zero third-party advertising SDKs**, zero cross-app tracking identifiers, and zero hidden telemetry collectors.

## 4. Data Export, Retention & Deletion
- **Export:** You can export your amortization schedules to CSV/PDF or back up your workspace to local JSON at any time.
- **Delete:** Deleting a loan locally removes its schedule and refinance quotes immediately. Uninstalling EquityTaper erases all local Room and DataStore data. To request deletion of optional Cloud Sync records, email `maanindersinghsidhu@gmail.com`.

## 5. Contact Us
If you have privacy questions, contact **Northfield Software LTD**, `89 Queens Head Road, Birmingham, UK`, at `maanindersinghsidhu@gmail.com`.
