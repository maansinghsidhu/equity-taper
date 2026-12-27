# EquityTaper

**EquityTaper** est un outil de niveau professionnel pour l'amortissement hypothécaire, les paiements bihebdomadaires et l'analyse du seuil de rentabilité du refinancement, développé par **Northfield Software LTD**.

## Vue d'ensemble

EquityTaper est conçu pour les propriétaires qui souhaitent réduire de plusieurs années leur échéancier d'amortissement hypothécaire, modéliser des remboursements anticipés de capital en bloc (lump-sum), suivre la suppression de l'assurance PMI et calculer les seuils exacts de rentabilité du refinancement — le tout localement avec une confidentialité totale et sans aucune information d'identification bancaire requise.

## Caractéristiques Principales

- **Moteur d'Amortissement au Centime Près**: Modélisation précise du calendrier d'amortissement BigDecimal pour les prêts hypothécaires à taux fixe et ajustable.
- **Simulateur Bihebdomadaire et en Bloc**: Modélisez les réductions bihebdomadaires et les remboursements anticipés de capital avec des options de rééchelonnement des paiements pour afficher immédiatement les mois économisés et les intérêts épargnés.
- **Suppression Automatique du PMI**: Suivi et notification automatiques des seuils de LTV à 78% et 80% pour la suppression de l'assurance emprunteur (PMI).
- **Analyseur de Seuil de Rentabilité NPV**: Calculez les horizons réels de rentabilité de la valeur actuelle nette (NPV) en tenant compte des frais de clôture, des points d'escompte et des nouveaux TAEG.
- **Analyseur de Documents Gemini 2.5 Flash**: Analyse par IA des estimations de prêt (Loan Estimates) et des déclarations de clôture directement dans des entrées d'amortissement structurées.
- **Widgets et Raccourcis Glance**: Widgets d'écran d'accueil et raccourcis d'application pour un accès instantané aux calculateurs d'amortissement.
- **Confidentialité Avant Tout**: Exécution 100% hors ligne sans connexion obligatoire et synchronisation cloud sécurisée optionnelle via Firebase.
- **Zéro Publicité**: Expérience d'outil prosumer propre et sans distraction.

## Tableau des Fonctionnalités

| Fonctionnalité | Niveau Gratuit | Niveau Pro |
| :--- | :---: | :---: |
| Amortissement au Centime Près et Simulateur Bihebdomadaire | ✅ | ✅ |
| Graphique à Double Courbe Capital vs. Intérêts | ✅ | ✅ |
| Remboursement en Bloc et Estimateur de PMI pour Prêt Unique | ✅ | ✅ |
| Exportation CSV d'Amortissement Mensuel sur 30 Ans | ✅ | ✅ |
| Analyseur Gemini 2.5 Flash Loan Estimate & Closing Disclosure | ❌ | ✅ |
| Synchronisation Cloud Sécurisée Multiappareil (Firebase Auth + Firestore) | ❌ | ✅ |
| Matrice de Refinancement Multilenteur et Seuil de Rentabilité des Points | ❌ | ✅ |
| Exportation PDF de Calendrier Personnalisé Client/Courtier | ❌ | ✅ |

## Politique de Confidentialité

Pour plus de détails sur la collecte de données et la confidentialité, veuillez consulter la [Politique de Confidentialité](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Instructions de Compilation

Pour compiler l'APK de débogage localement :

`ash
./gradlew assembleDebug
`

## Licence

Copyright © 2026 Northfield Software LTD. Sous licence Apache-2.0.
