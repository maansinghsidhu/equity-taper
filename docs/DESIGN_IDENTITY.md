# EquityTaper — Design Identity & Visual Craft Contract

## 1. Visual Archetype
**Architectural Blueprint & Brass Instrument** — precision `1.dp` drafting grids, warm architectural vellum paper surfaces, high-contrast cobalt blueprint ink, and calibrated brass telemetry gauges. Zero generic Material purple, zero cluttered shadows, zero ad banners, and instant offline-first clarity on cold launch.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Light Mode (Drafting Vellum)**
  - `background` / `surface`: `#FBF9F5` (Warm Vellum Paper)
  - `surfaceContainerLow`: `#F4F0E8` · `surfaceContainer`: `#ECE6DA` · `surfaceContainerHigh`: `#E3DCCE`
  - `onSurface` / `onBackground`: `#111827` (Drafting Charcoal — ~18:1 contrast on `#FBF9F5`)
  - `onSurfaceVariant`: `#4B5563` (Slate Ink — ~7.0:1 contrast on `#FBF9F5`)
  - `primary`: `#1E40AF` (Blueprint Cobalt — ~8.4:1 on `#FBF9F5`, `#FFFFFF` onPrimary ~8.6:1)
  - `primaryContainer`: `#DBEAFE` · `onPrimaryContainer`: `#1E3A8A`
  - `secondary`: `#9A4206` / `#B45309` (Calibrated Brass — `#B45309` ~5.1:1 on `#FBF9F5`, `#FFFFFF` on `#B45309` ~5.38:1)
  - `secondaryContainer`: `#FEF3C7` · `onSecondaryContainer`: `#78350F`
  - `tertiary`: `#0F766E` (Patina Verdigris for PMI drop-off / equity milestones)
  - `outline`: `#C5BCA8` · `outlineVariant`: `#DFD8C8`
  - `error`: `#B91C1C` · `onError`: `#FFFFFF`
- **Dark Mode (Night Blueprint)**
  - `background` / `surface`: `#12151B` (Slate Blueprint Night)
  - `surfaceContainerLow`: `#181C24` · `surfaceContainer`: `#1E232D` · `surfaceContainerHigh`: `#252B37`
  - `onSurface` / `onBackground`: `#F3F4F6` (~17:1 contrast on `#12151B`)
  - `onSurfaceVariant`: `#9CA3AF` (~7.1:1 contrast on `#12151B`)
  - `primary`: `#93C5FD` (Luminous Cyan-Cobalt — ~9.8:1 on `#12151B`, `onPrimary` `#0F172A`)
  - `primaryContainer`: `#1E3A8A` · `onPrimaryContainer`: `#DBEAFE`
  - `secondary`: `#FBBF24` (Luminous Brass — ~10.5:1 on `#12151B`, `onSecondary` `#291800`)
  - `secondaryContainer`: `#451A03` · `onSecondaryContainer`: `#FDE68A`
  - `tertiary`: `#2DD4BF` (Verdigris Telemetry)
  - `outline`: `#3B4455` · `outlineVariant`: `#2A313E`
- **Dynamic Color**: Optional Material You toggle in Settings (`useDynamicColor = false` by default so screenshots and first impression showcase the signature Blueprint & Brass palette).

## 3. Typography System (`res/font/` + `tnum`)
- **Display & Section Headers**: `Fraunces` (`res/font/fraunces.ttf`) — editorial architectural authority.
- **UI Body, Labels & Controls**: `Plus Jakarta Sans` (`res/font/plus_jakarta_sans.ttf`) — crisp legibility up to `150%` `fontScale`.
- **Amortization Ledger, Currency & Telemetry**: `IBM Plex Mono` (`ibm_plex_mono_regular.ttf`, `ibm_plex_mono_medium.ttf`, `ibm_plex_mono_semibold.ttf`) with `fontFeatureSettings = "tnum"` on every numeric metric, slider readout, and amortization table cell.

## 4. Bespoke UX Architecture & Interactive Canvas
- **Navigation Paradigm**: **Split-Pane Amortization Inspector with Synchronized Timeline Scrubber**.
  - Compact screens: Persistent upper Blueprint Telemetry + Interactive Curve Scrubber paired with a segmented lower Workbench (`Schedule`, `Curtail & Recast`, `Refi Matrix`, `Loan & AI`), plus top-bar quick actions (`Export`, `Sync`, `Pro`, `Settings`).
  - Expanded / Landscape screens (`width >= 600.dp`): True side-by-side Split-Pane with the Synchronized Curve Scrubber on the left and live Inspector / Refi Matrix on the right.
- **Signature Compose `Canvas`**: `SynchronizedAmortizationCanvas` — plots baseline vs accelerated principal balance curves on a drafting grid, shades the brass interest-saved envelope, marks 80%/78% LTV PMI drop-off and lump-sum recast impulses, and supports horizontal touch scrubbing with `HapticFeedbackType.TextHandleMove` + `AnimatedContent` months-shaved delta.

## 5. Native Android Superpowers & Accessibility
- **Jetpack Glance Widget**: `EquityPayoffWidget` displaying active loan name, equity percentage, payoff countdown, and cumulative interest saved.
- **Static App Shortcuts**: `Extra Payment Sim` and `Refi Check` in `res/xml/shortcuts.xml`.
- **Accessibility & Edge-to-Edge**: `enableEdgeToEdge()`, `safeDrawing` insets, minimum `48.dp` touch targets, `contentDescription` on all interactive icons, `150%` fontScale resilient wrapping layouts, and `testTagsAsResourceId = true` on root Compose container.
