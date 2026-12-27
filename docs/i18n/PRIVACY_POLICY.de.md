# EquityTaper Datenschutzrichtlinie

**Gültigkeitsdatum:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** maanindersinghsidhu@gmail.com

## 1. Zentrale Datenschutzarchitektur (Offline-First)
EquityTaper ist als **offline-first Hypothekenamortisations-, Tilgungs- und Refinanzierungs-Break-Even-Workbench** konzipiert. Zentrale Finanzberechnungen, Amortisationspläne, Sondertilgungen, PMI-Wegfallprognosen, CSV-Exporte und gebrandete PDF-Berichte werden **zu 100% lokal auf Ihrem Gerät** ausgeführt.

- Wir verlangen **keine** Kontoerstellung oder Bankdaten, um EquityTaper zu nutzen.
- Alle Hypothekenprofile, Sondertilgungsereignisse und Refinanzierungsszenarien werden privat auf Ihrem Gerät in einer verschlüsselten lokalen Room-Datenbank und Jetpack DataStore-Präferenzen gespeichert.
- Unverschlüsselte Android-Auto-Backups schließen Ihre lokale Room-Hypothekendatenbank aus.

## 2. Optionale Cloud-Funktionen und Dienste von Drittanbietern
Netzwerkanfragen finden **nur** statt, wenn Sie explizit eine optionale Online-Funktion aufrufen:

1. **Optionale Multi-Device-Cloud-Synchronisierung (Pro):** Wenn Sie sich mit dem Google Credential Manager (Google Sign-In) anmelden und auf **Sync Cloud** tippen, authentifiziert sich EquityTaper über einen isolierten Tenant der Firebase Identity Platform (equity-taper-56ejh) und speichert Ihr verschlüsseltes, nutzerspezifisches Hypotheken-JSON-Dokument in unserer benannten Cloud Firestore-Datenbank (equity-taper). Nur Ihr authentifiziertes Konto kann Ihre mandantenisolierten Datensätze lesen oder löschen.
2. **Optionaler Gemini 2.5 Flash Closing Disclosure Parser (Pro):** Wenn Sie auf **Terms extrahieren** oder **Foto auswählen** tippen, wird der Text oder das ausgewählte Bild über TLS mittels Firebase AI Logic an das Gemini 2.5 Flash-Modell von Google übertragen — ausschließlich, um strukturierte Kapital-, Effektivzins-, Treuhandkonto (Escrow)-, PMI-, Bereitstellungs- und Abschlusskostenwerte zurück auf Ihr Gerät zu parsen.
3. **Google Play Billing:** In-App-Abonnements (equitytaper_pro_monthly, equitytaper_pro_yearly) und die lebensalterfreie Freischaltung (equitytaper_pro_lifetime) werden streng über Google Play Billing abgewickelt. Northfield Software LTD empfängt oder speichert niemals Ihre Zahlungskartendaten.

## 3. Keine Werbung und kein Verhaltens-Tracking
EquityTaper enthält **keine Werbe-SDKs von Drittanbietern**, keine appübergreifenden Tracking-Kennungen und keine versteckten Telemetriesammler.

## 4. Datenexport, Aufbewahrung und Löschung
- **Export:** Sie können Ihre Amortisationspläne jederzeit nach CSV/PDF exportieren oder Ihren Arbeitsbereich in lokales JSON sichern.
- **Löschung:** Das lokale Löschen eines Darlehens entfernt dessen Zeitplan und Refinanzierungsangebote sofort. Das Deinstallieren von EquityTaper löscht alle lokalen Room- und DataStore-Daten. Um die Löschung optionaler Cloud-Synchronisierungsdatensätze anzufordern, senden Sie eine E-Mail an maanindersinghsidhu@gmail.com.

## 5. Kontaktieren Sie uns
Wenn Sie Fragen zum Datenschutz haben, wenden Sie sich an **Northfield Software LTD**, 89 Queens Head Road, Birmingham, UK, unter maanindersinghsidhu@gmail.com.
