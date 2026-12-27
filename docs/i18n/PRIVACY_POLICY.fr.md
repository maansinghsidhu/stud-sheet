# Politique de Confidentialité — StudSheet (`com.northfield.studsheet`)

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**URL de la politique en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Fonctionnement Hors Ligne (Local-First)
StudSheet fonctionne 100 % hors ligne par défaut. Tous les métrés de plaques de plâtre, ouvertures, calculs d'ossature, catalogues de prix unitaires et historiques de chantiers sont stockés localement sur votre appareil dans Room SQLite et Android DataStore. Nous n'exigeons aucune création de compte et StudSheet ne contient aucun kit de développement publicitaire ni traceur d'analyse tiers.

## 2. Connexion Google Optionnelle & Synchronisation Cloud (Pro)
Si vous choisissez de vous connecter via Google Credential Manager pour synchroniser vos projets entre plusieurs appareils, StudSheet s'authentifie à l'aide de Firebase Identity Platform (locataire `stud-sheet-wo23f`) et stocke uniquement vos enregistrements de métrés synchronisés sous votre chemin privé `users/{uid}` dans Cloud Firestore (`stud-sheet`). Vous pouvez vous déconnecter à tout moment en conservant vos données locales intactes.

## 3. Extraction Optionnelle de Plans et Photos de Murs par IA (Pro)
Lorsque vous sélectionnez un plan ou une photo de mur ossaturé via le sélecteur de photos Android sans permission (`PickVisualMedia`), StudSheet transmet uniquement cette image sélectionnée à Firebase AI Logic (`gemini-2.5-flash`) pour extraire les dimensions des pièces et les ouvertures. StudSheet ne demande pas de permissions étendues telles que `READ_MEDIA_IMAGES` ou `CAMERA`.

## 4. Facturation Google Play
Les abonnements et les achats à vie intégrés à l'application sont traités exclusivement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte de paiement.

## 5. Contact & Suppression de Données
Pour demander la suppression de données cloud synchronisées ou poser des questions relatives à la confidentialité, contactez `maanindersinghsidhu@gmail.com`.
