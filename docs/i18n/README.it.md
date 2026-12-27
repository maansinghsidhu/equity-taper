# EquityTaper

**EquityTaper** è uno strumento di livello professionale per l'ammortamento dei mutui, piani di ammortamento bisettimanali e analisi del punto di pareggio (break-even) per il rifinanziamento, sviluppato da **Northfield Software LTD**.

## Panoramica

EquityTaper è progettato per i proprietari di immobili che desiderano tagliare anni dal loro piano di ammortamento del mutuo, modellare rimborsi di capitale una tantum (lump-sum), monitorare la rimozione dell'assicurazione PMI e calcolare esatti punti di pareggio per il rifinanziamento, il tutto in modalità locale con completa privacy e senza credenziali bancarie richieste.

## Caratteristiche Principali

- **Motore di Ammortamento al Centesimo Esatto**: Modellazione precisa del piano di ammortamento BigDecimal per mutui a tasso fisso e variabile.
- **Simulatore Bisettimanale e Una Tantum**: Modella riduzioni bisettimanali e pagamenti extra in conto capitale con opzioni di ricalcolo della rata per visualizzare immediatamente la telemetria di mesi e interessi risparmiati.
- **Rimozione Automatica del PMI**: Monitoraggio automatico e notifica delle soglie LTV al 78% e 80% per la rimozione dell'Assicurazione Mutuo Privata (PMI).
- **Analizzatore di Break-Even di Rifinanziamento NPV**: Calcola i reali orizzonti di pareggio del valore attuale netto (NPV) tenendo conto dei costi di chiusura, punti di sconto e nuovi TAEG.
- **Analizzatore di Documenti Gemini 2.5 Flash**: Analisi basata su IA di stime di prestito (Loan Estimates) e informative di chiusura direttamente in voci di ammortamento strutturate.
- **Widget e Scorciatoie Glance**: Widget per la schermata iniziale e scorciatoie dell'app per un accesso istantaneo ai calcolatori di ammortamento.
- **Privacy al Primo Posto**: Esecuzione offline al 100% senza accesso obbligatorio e sincronizzazione cloud sicura opzionale tramite Firebase.
- **Zero Annunci**: Esperienza di lavoro prosumer pulita e priva di distrazioni.

## Tabella delle Funzionalità

| Funzionalità | Livello Gratuito | Livello Pro |
| :--- | :---: | :---: |
| Amortamento al Centesimo ed Calcolatore Bisettimanale | ✅ | ✅ |
| Grafico a Doppia Curva Capitale vs. Interessi | ✅ | ✅ |
| Ricalcolo Una Tantum e Stimatore PMI per Prestito Singolo | ✅ | ✅ |
| Esportazione CSV di Ammortamento Mensile a 30 Anni | ✅ | ✅ |
| Analizzatore Gemini 2.5 Flash Loan Estimate & Closing Disclosure | ❌ | ✅ |
| Sincronizzazione Cloud Sicura Multidispositivo (Firebase Auth + Firestore) | ❌ | ✅ |
| Matrice di Break-Even per Rifinanziamento e Punti Multilender | ❌ | ✅ |
| Esportazione PDF del Piano con Marchio Cliente/Broker | ❌ | ✅ |

## Politica sulla Riservatezza

Per i dettagli relativi alla raccolta dati e alla privacy, consultare la [Politica sulla Privacy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Istruzioni di Compilazione

Per compilare l'APK di debug localmente:

`ash
./gradlew assembleDebug
`

## Licenza

Copyright © 2026 Northfield Software LTD. Concesso in licenza sotto Apache-2.0 License.
