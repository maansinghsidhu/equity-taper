# EquityTaper

**EquityTaper** ist ein professionelles Werkzeug für Hypothekenamortisation, zweiwöchentliche Tilgungspläne und Refinanzierungs-Break-Even-Analysen, entwickelt von **Northfield Software LTD**.

## Übersicht

EquityTaper wurde für Hausbesitzer entwickelt, die Jahre von ihrem Hypotheken-Amortisationsplan streichen, Sondertilgungen (Lump-Sum) modellieren, den Wegfall der PMI-Versicherung verfolgen und exakte Refinanzierungs-Break-Even-Punkte berechnen möchten — alles lokal mit vollständiger Privatsphäre und ohne erforderliche Bankdaten.

## Hauptmerkmale

- **Zentengenaue Amortisations-Engine**: Präzise BigDecimal-Amortisationsplanmodellierung für feste und variable Hypotheken.
- **Zweiwöchentlicher und Sondertilgungs-Simulator**: Modellieren Sie zweiwöchentliche Tilgungen und Sondertilgungen mit optionaler Zahlungsanpassung, um sofortige Telemetriedaten zu eingesparten Monaten und Zinsen zu sehen.
- **Automatischer PMI-Wegfall**: Automatische Verfolgung und Benachrichtigung über 78%- und 80%-Belleihungsgrenzen (LTV) für die Entfernung der privaten Hypothekenversicherung.
- **NPV-Refinanzierungs-Break-Even-Analyzer**: Berechnen Sie echte Barwert-Break-Even-Horizonte unter Berücksichtigung von Abschlusskosten, Disagio-Punkten und neuen effektiven Jahreszinsen.
- **Gemini 2.5 Flash Dokumenten-Parser**: KI-gestützte Analyse von Darlehensschätzungen (Loan Estimates) und Abschlussdokumenten direkt in strukturierte Amortisationseingaben.
- **Glance Widgets & Shortcuts**: Startbildschirm-Widgets und App-Verknüpfungen für den sofortigen Zugriff auf Amortisationsrechner.
- **Datenschutz an erster Stelle**: 100% Offline-Ausführung ohne erzwungene Anmeldung und optionale sichere Multi-Geräte-Synchronisierung über Firebase.
- **Keine Werbung**: Saubere, ablenkungsfreie Prosumer-Workbench-Erfahrung.

## Funktionsübersicht

| Funktion | Free-Stufe | Pro-Stufe |
| :--- | :---: | :---: |
| Zentengenaue Amortisation & Zweiwöchentlicher Rechner | ✅ | ✅ |
| Dual-Kurven-Diagramm (Kapital vs. Zinsen) | ✅ | ✅ |
| Einzeldarlehens-Sondertilgung & PMI-Schätzer | ✅ | ✅ |
| 30-Jahres-Monatsamortisations-CSV-Export | ✅ | ✅ |
| Gemini 2.5 Flash Loan Estimate & Closing Disclosure Parser | ❌ | ✅ |
| Sichere Cloud-Synchronisierung über mehrere Geräte (Firebase Auth + Firestore) | ❌ | ✅ |
| Multi-Lender-Refinanzierungs- & Punkte-Break-Even-Matrix | ❌ | ✅ |
| Branding-konformer Client/Broker PDF-Zeitplanexport | ❌ | ✅ |

## Datenschutzrichtlinie

Einzelheiten zur Datenerhebung und zum Datenschutz finden Sie in der [Datenschutzrichtlinie](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Build-Anweisungen

So erstellen Sie das Debug-APK lokal:

`ash
./gradlew assembleDebug
`

## Lizenz

Copyright © 2026 Northfield Software LTD. Lizenziert unter der Apache-2.0-Lizenz.
