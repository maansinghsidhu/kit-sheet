# KitSheet — Console de Gestion de Valises de Matériel, Heures Sup' et Feuilles de Call Sheet

**KitSheet** (`com.northfield.kitsheet`) est une console de production Android native et orientée hors-ligne conçue pour les directeurs de la photographie, premiers assistants caméra (1st AC), gaffers, preneurs de son et opérateurs AV indépendants. Suivez des valises Pelican et des plateaux en mousse imbriqués avec leurs numéros de série et valeurs de remplacement, vérifiez le chargement et la clôture avec des alertes de composants manquants, calculez en temps réel les heures supplémentaires (10h/12h) et les frais de kit, et générez des feuilles de service (call sheets) propres, directement hors-ligne.

## Fonctionnalités Clés
- **Arborescence de Valises Imbriquées &amp; Plateaux en Mousse**: Organisez des valises rigides avec poids (`lbs`), valeurs de remplacement (`$`), statut de propriété (personnel vs. sous-location) et vérification rapide par glissement (Load-In / Wrap-Out).
- **Canevas Interactif de Chargement &amp; Chronologie des Heures Sup'**: Compteur de vérification de valise en direct avec alerte de bouclage, couplé à un curseur tactile d'heures sup' de 10h/12h par incréments de `0.25h` (`1.5x` pour les heures 9 à 10, `2.0x` pour les heures 11+).
- **Scanner Studio CameraX &amp; Tuile de Paramètres Rapides**: Lampe torche de studio sombre + capture de numéro de série/valise, et tuile de Paramètres Rapides pour le mode de vérification de clôture en un geste.
- **Générateur de Feuilles de Service &amp; Exportations**: Export de manifestes de matériel en texte brut et CSV sécurisé (Gratuit), plus l'extraction de notes de production par Gemini 2.5 Flash, des PDF de Carnet d'Assurance &amp; Feuilles de Service personnalisés, et la synchronisation cloud Google optionnelle (Pro).
- **Fonctionnement Hors-Ligne &amp; Zéro Publicité**: Les listes de contrôle, les calculs de taux journalier et la création de feuilles de service fonctionnent à 100% hors-ligne sans connexion obligatoire.

## Compiler depuis les Sources
```bash
./gradlew assembleDebug
```
