# Politique de Confidentialité — KitSheet

**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**Paquet :** `com.northfield.kitsheet`  
**Date d'Entrée en Vigueur :** 28 décembre 2026

## 1. Stockage Hors-Ligne
KitSheet stocke vos inventaires de valises Pelican, numéros de série, tarifs de base et feuilles de route localement sur votre appareil à l'aide d'Android Room et DataStore. Aucun compte ni connexion n'est requis pour utiliser les fonctionnalités principales.

## 2. Autorisation de la Caméra
`android.permission.CAMERA` est utilisée exclusivement lorsque vous ouvrez le Scanner de Séries et Valises pour photographier des étiquettes de matériel ou le contenu des valises. Les photos ne sont jamais téléchargées à moins que vous ne déclenchiez explicitement l'analyse Gemini AI en mode Pro.

## 3. Synchronisation Cloud & Gemini AI (Pro)
Si vous choisissez de vous connecter avec Google dans les paramètres Pro, vos données sont authentifiées via Firebase Identity Platform (`kit-sheet-mjbgx`) et synchronisées uniquement avec votre enregistrement utilisateur privé dans Cloud Firestore (`kit-sheet`). Lors de l'utilisation de l'extracteur de brief ou de l'audit photo Gemini AI, les textes ou images soumis sont traités via Firebase AI Logic (`gemini-2.5-flash`) strictement pour renvoyer les données structurées.

## 4. Achats et Publicité
Les abonnements et déblocages à vie intégrés sont traités en toute sécurité via Google Play Billing. KitSheet contient **zéro SDK publicitaire tiers** et **zéro suivi comportemental**.

## 5. Contact et Suppression des Données
Pour demander la suppression des enregistrements synchronisés dans le cloud ou poser des questions sur la confidentialité, envoyez un e-mail à `maanindersinghsidhu@gmail.com`.
