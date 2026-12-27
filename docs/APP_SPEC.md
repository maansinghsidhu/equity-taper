# EquityTaper (`equity-taper`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #28 of 150 (Wave 1 · Position #28/30)
- **Package ID:** `com.northfield.equitytaper`
- **Google Play Title (`<= 30` chars):** `EquityTaper: Mortgage & Refi`
- **Cluster & Pillar:** `C4` — Personal Wealth Modeling, Tax/Freelance Ops, Home Lifecycle & Travel Planning (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `equity-taper-56ejh`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `equity-taper`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Mortgage recast, biweekly curtailment & refinance breakeven analyzer
- **Competitor Gap Verified:** Play Store mortgage payoff apps (e.g., Mortgage Payoff Track, Sprive, Changed) suffer frequent 1-star reviews over extra-principal payments failing to save across updates, broken open-banking connections, and confusing cashback claims. EquityTaper stores exact-cent amortization locally with zero bank credentials and models lump-sum recasts and refi breakeven cleanly.
- **Primary ASO Keyword:** `mortgage payoff calculator`
- **Secondary ASO Keywords:** `mortgage recast calculator`, `refinance breakeven analyzer`, `biweekly mortgage amortization`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Amortization Inspector with Synchronized Timeline Scrubber**
- **Design Archetype:** Architectural Blueprint & Brass Instrument — precision hairline grids, warm paper surface, and high-contrast cobalt/brass telemetry
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FBF9F5` · Dark Surface: `#12151B`
  - Primary Accent: `#1E40AF` · Secondary Accent: `#B45309`
- **Typography Pairing:** Fraunces (Headers) + Plus Jakarta Sans (UI) + IBM Plex Mono (Amortization Tables) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Synchronized Amortization Curve Scrubber with draggable Lump-Sum Recast & Extra-Monthly sliders showing instant months-shaved delta
- **Native Android Superpower:** App Shortcuts (Extra Payment Sim / Refi Check) + Glance Home Equity & Payoff Countdown Widget
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Exact-cent BigDecimal mortgage engine modeling fixed/ARM schedules, biweekly vs monthly payments, lump-sum principal curtailment with optional payment recast, 78%/80% LTV PMI drop-off automation, and NPV refinance breakeven inclusive of closing costs and discount points.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline exact-cent mortgage amortization, biweekly & extra-principal calculator with zero ads
- Interactive Dual-Curve Principal vs Interest graph with live payoff-date & interest-saved delta
- Complete single-loan lump-sum recast & PMI drop-off estimator
- Full 30-year month-by-month amortization CSV export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`equitytaper_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`equitytaper_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`equitytaper_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash Loan Estimate & Closing Disclosure PDF/photo parser
- Multi-device cloud sync via Firebase Auth (Google Sign-In) & Cloud Firestore
- Side-by-side multi-lender Refinance & Points Breakeven Matrix
- Client/broker-ready Branded PDF Amortization & Curtailment Schedule export
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Closing Disclosure & Loan Estimate Parser: extracts principal, APR, escrow taxes/insurance, PMI, and origination fees from a lender PDF/photo into structured JSON for instant refi breakeven modeling.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`mortgages`, `extra_payment_events`, `refi_scenarios`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-loan-amortization-setup.yaml`
- `.maestro/02-lump-sum-recast-sim.yaml`
- `.maestro/03-refi-breakeven-report.yaml`
