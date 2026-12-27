# Politique de Confidentialité d'EquityTaper

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact :** maanindersinghsidhu@gmail.com

## 1. Architecture de Confidentialité Centrale (Hors Ligne)
EquityTaper est conçu comme un **outil d'amortissement hypothécaire, de réduction de capital et de seuil de rentabilité de refinancement fonctionnant hors ligne**. Les calculs financiers de base, les calendriers d'amortissement, les remboursements en bloc, les projections de suppression du PMI, les exportations CSV et les rapports PDF personnalisés s'exécutent **100% localement sur votre appareil**.

- Nous ne exigeons **pas** la création de compte ni d'informations d'identification bancaire pour utiliser EquityTaper.
- Tous les profils hypothécaires, événements de capital et scénarios de refinancement sont stockés en toute sécurité sur votre appareil dans une base de données locale chiffrée Room et les préférences Jetpack DataStore.
- La sauvegarde automatique Android non chiffrée exclut votre base de données hypothécaire locale Room.

## 2. Fonctionnalités Cloud Optionnelles et Services Tiers
Les requêtes réseau se produisent **uniquement** lorsque vous invoquez explicitement une fonctionnalité en ligne optionnelle :

1. **Synchronisation Cloud Multiappareil Optionnelle (Pro) :** Si vous choisissez de vous connecter avec Google Credential Manager (Google Sign-In) et de toucher **Sync Cloud**, EquityTaper s'authentifie via un locataire isolé Firebase Identity Platform (equity-taper-56ejh) et stocke votre document JSON hypothécaire chiffré et associé à l'utilisateur dans notre base de données Cloud Firestore nommée (equity-taper). Seul votre compte authentique peut lire ou supprimer vos enregistrements isolés par locataire.
2. **Analyseur Optionnel Gemini 2.5 Flash Closing Disclosure (Pro) :** Si vous touchez **Extraire les Termes** ou **Choisir une Photo**, le texte ou l'image sélectionnée est transmis via TLS par le biais de Firebase AI Logic au modèle Gemini 2.5 Flash de Google uniquement pour analyser les chiffres structurés du capital, du TAEG, du compte séquestre (escrow), du PMI, des frais d'origination et des frais de clôture sur votre appareil.
3. **Google Play Billing :** Les abonnements intégrés à l'application (equitytaper_pro_monthly, equitytaper_pro_yearly) et le déverrouillage à vie (equitytaper_pro_lifetime) sont traités strictement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte de paiement.

## 3. Zéro Publicité et Zéro Suivi Comportemental
EquityTaper contient **zéro SDK publicitaire tiers**, zéro identifiant de suivi inter-applications et zéro collecteur de télémétrie caché.

## 4. Exportation, Conservation et Suppression des Données
- **Exportation :** Vous pouvez exporter vos calendriers d'amortissement au format CSV/PDF ou sauvegarder votre espace de travail en JSON local à tout moment.
- **Suppression :** La suppression locale d'un prêt efface immédiatement son échéancier et ses offres de refinancement. La désinstallation d'EquityTaper efface toutes les données locales Room et DataStore. Pour demander la suppression des enregistrements de synchronisation cloud optionnels, envoyez un e-mail à maanindersinghsidhu@gmail.com.

## 5. Nous Contacter
Si vous avez des questions concernant la confidentialité, contactez **Northfield Software LTD**, 89 Queens Head Road, Birmingham, UK, à l'adresse maanindersinghsidhu@gmail.com.
