# Politique de Confidentialité — KitSheet

**Développeur:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse:** 89 Queens Head Road, Birmingham, R-U  
**Package:** `com.northfield.kitsheet`  
**Date d\'effet:** 28 décembre 2026

## 1. Stockage Hors-Ligne Prioritaire
KitSheet stocke vos inventaires de valises Pelican, numéros de série de matériel, barèmes journaliers et feuilles de service localement sur votre appareil via Android Room et DataStore. Aucun compte ni connexion n'est requis pour utiliser les fonctionnalités principales.

## 2. Autorisation de la Caméra
`android.permission.CAMERA` est utilisée exclusivement lorsque vous ouvrez le scanner de numéros de série et de valises intégré pour photographier des étiquettes de matériel ou le contenu des valises. Les photos ne sont jamais téléchargées, sauf si vous déclenchez explicitement l'analyse par l'IA Gemini en mode Pro.

## 3. Synchronisation Cloud Optionnelle &amp; IA Gemini (Pro)
Si vous choisissez de vous connecter avec Google dans les paramètres Pro, vos données sont authentifiées via Firebase Identity Platform (`kit-sheet-mjbgx`) et synchronisées uniquement vers votre dossier utilisateur privé dans Cloud Firestore (`kit-sheet`). Lors de l'utilisation de l'extraction de brief ou de photo de valise par Gemini AI, les textes ou images soumis sont traités par Firebase AI Logic (`gemini-2.5-flash`) dans le seul but de renvoyer des données structurées de feuille de service ou de numéros de série.

## 4. Achats et Publicité
Les abonnements intégrés et les déblocages à vie sont traités de manière sécurisée via Google Play Billing. KitSheet ne contient **aucun SDK publicitaire tiers** et **aucun suivi comportemental**.

## 5. Contact &amp; Suppression des Données
Pour demander la suppression des enregistrements synchronisés dans le cloud ou poser des questions relatives à la confidentialité, envoyez un e-mail à `maanindersinghsidhu@gmail.com`.
