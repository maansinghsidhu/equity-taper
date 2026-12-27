# EquityTaper

**EquityTaper** is a professional-grade mortgage amortization, biweekly curtailment, and refinance breakeven workbench engineered by **Northfield Software LTD**.

## Overview

EquityTaper is designed for homeowners who want to slash years off their mortgage amortization schedule, model lump-sum principal recasts, track PMI drop-off, and calculate exact refinance break-even points—all locally with complete privacy and zero bank credentials required.

## Key Features

- **Exact-Cent Amortization Engine**: Precise BigDecimal amortization schedule modeling fixed and adjustable-rate mortgages.
- **Biweekly & Lump-Sum Simulator**: Model biweekly curtailments and lump-sum principal paydowns with optional payment recasts to see immediate months-shaved and interest-saved telemetry.
- **Automated PMI Drop-Off**: Automatic tracking and notification of 78% and 80% LTV thresholds for Private Mortgage Insurance removal.
- **NPV Refinance Breakeven Analyzer**: Calculate true net present value break-even horizons accounting for closing costs, discount points, and new APRs.
- **Gemini 2.5 Flash Document Parser**: AI-powered parsing of Loan Estimates and Closing Disclosures directly into structured amortization inputs.
- **Glance Widgets & Shortcuts**: Home screen widgets and app shortcuts for instant access to amortization calculators.
- **Privacy First**: 100% offline-first execution with zero forced login and optional secure multi-device sync via Firebase.
- **Zero Ads**: Clean, distraction-free prosumer workbench experience.

## Feature Table

| Feature | Free Tier | Pro Tier |
| :--- | :---: | :---: |
| Exact-Cent Amortization &amp; Biweekly Calculator | ✅ | ✅ |
| Dual-Curve Principal vs. Interest Graph | ✅ | ✅ |
| Single-Loan Lump-Sum Recast &amp; PMI Estimator | ✅ | ✅ |
| 30-Year Month-by-Month Amortization CSV Export | ✅ | ✅ |
| Gemini 2.5 Flash Loan Estimate &amp; Closing Disclosure Parser | ❌ | ✅ |
| Multi-Device Secure Cloud Sync (Firebase Auth + Firestore) | ❌ | ✅ |
| Multi-Lender Refinance &amp; Points Breakeven Matrix | ❌ | ✅ |
| Branded Client/Broker PDF Schedule Export | ❌ | ✅ |

## Privacy Policy

For details regarding data collection and privacy, please consult the [Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Build Instructions

To build the debug APK locally:

```bash
./gradlew assembleDebug
```

## License

Copyright © 2026 Northfield Software LTD. Licensed under the Apache-2.0 License.
