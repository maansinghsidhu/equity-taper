# Politica sulla Privacy di EquityTaper

**Data di Entrata in Vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** maanindersinghsidhu@gmail.com

## 1. Architettura di Privacy Centrale (Offline-First)
EquityTaper è progettato come un **strumento offline-first per l'ammortamento dei mutui, riduzione del capitale e pareggio del rifinanziamento**. I calcoli finanziari principali, i piani di ammortamento, i ricalcoli in conto capitale, le proiezioni di rimozione del PMI, le esportazioni CSV e i rapporti PDF personalizzati vengono eseguiti **al 100% localmente sul tuo dispositivo**.

- **Non** richiediamo la creazione di account o credenziali bancarie per utilizzare EquityTaper.
- Tutti i profili di mutuo, gli eventi di capitale e gli scenari di rifinanziamento sono archiviati in modo privato sul tuo dispositivo all'interno di un database Room locale crittografato e preferenze Jetpack DataStore.
- Il backup automatico Android non crittografato esclude il database Room del mutuo locale.

## 2. Funzionalità Cloud Opzionali e Servizi di Terze Parti
Le richieste di rete si verificano **solo** quando invochi esplicitamente una funzionalità online opzionale:

1. **Sincronizzazione Cloud Multidispositivo Opzionale (Pro):** Se scegli di accedere con Google Credential Manager (Google Sign-In) e tocchi **Sync Cloud**, EquityTaper si autentica tramite un tenant isolato di Firebase Identity Platform (equity-taper-56ejh) e memorizza il tuo documento JSON di mutuo crittografato associato all'utente all'interno del nostro database Cloud Firestore denominato (equity-taper). Solo il tuo account autenticato può leggere o eliminare i tuoi record isolati per tenant.
2. **Analizzatore Opzionale Gemini 2.5 Flash Closing Disclosure (Pro):** Se tocchi **Estrai Termini** o **Scegli Foto**, il testo o l'immagine selezionata viene trasmessa tramite TLS tramite Firebase AI Logic al modello Gemini 2.5 Flash di Google esclusivamente per analizzare cifre strutturate di capitale, TAEG, conto vincolato (escrow), PMI, origination e costi di chiusura direttamente sul tuo dispositivo.
3. **Google Play Billing:** Gli abbonamenti in-app (equitytaper_pro_monthly, equitytaper_pro_yearly) e lo sblocco a vita (equitytaper_pro_lifetime) sono gestiti rigorosamente da Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dati della tua carta di pagamento.

## 3. Zero Annunci e Zero Tracciamento Comportamentale
EquityTaper contiene **zero SDK pubblicitari di terze parti**, zero identificatori di tracciamento tra app e zero raccoglitori di telemetria nascosti.

## 4. Esportazione, Conservazione ed Eliminazione dei Dati
- **Esportazione:** Puoi esportare i tuoi piani di ammortamento in CSV/PDF o eseguire il backup del tuo spazio di lavoro in JSON locale in qualsiasi momento.
- **Eliminazione:** L'eliminazione di un prestito localmente rimuove immediatamente il relativo piano e le offerte di rifinanziamento. La disinstallazione di EquityTaper cancella tutti i dati locali Room e DataStore. Per richiedere l'eliminazione dei record di Sincronizzazione Cloud opzionali, invia un'e-mail a maanindersinghsidhu@gmail.com.

## 5. Contattaci
Se hai domande sulla privacy, contatta **Northfield Software LTD**, 89 Queens Head Road, Birmingham, UK, all'indirizzo maanindersinghsidhu@gmail.com.
