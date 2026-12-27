# StudSheet (`com.northfield.studsheet`)

**Plaques de plâtre, enduit, bande et ossature bois/métal en quelques secondes.**

StudSheet est une application Android de qualité commerciale conçue pour les plaquistes, les joints, les monteurs d'ossature et les entrepreneurs généraux utilisant Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) et la synchronisation Cloud Firestore cloisonnée par locataire.

## Fonctionnalités Clés

- **Version Gratuite 100% Hors Ligne**: Aucun compte requis, zéro publicité, calcul instantané des plaques de plâtre par pièce (`4x8`, `4x9`, `4x10`, `4x12`) avec optimisation de pose horizontale vs verticale et déduction des ouvertures.
- **Grille Interactive d'Élévation de Mur**: Touchez directement la grille du plan à l'échelle pour placer ou inspecter portes et fenêtres avec entraxe de `16"`/`24"` et joints alternés.
- **Calculs de Finition USG Niveau 1–5**: Seaux d'enduit à joints (`4.5 gal`), rouleaux de bande papier/maille, corniches de `8/10/12 pieds` et comptage de vis pour plaques (`~1.25/pi²`).
- **Ossature Bois & Métal**: Montants en bois `2x4`/`2x6` et métalliques `3-5/8"`/`6"` (`25ga`/`20ga`), incluant lisses/rails, montants king/jack/cripple et bois de linteau.
- **Superpouvoirs Natifs Android**: Raccourcis d'application statiques (*Nouvelle pièce en plaques de plâtre*, *Cloison en montants métalliques*, *Contrôle d'enduit et de bande*), importation par partage de fichier CSV et widget d'écran d'accueil Jetpack Glance.
- **Niveau Pro (Google Play Billing v8)**: Extracteur multimodal de plans et photos de murs par IA (`gemini-2.5-flash`), propositions d'offres commerciales en PDF avec logo personnalisé, catalogues de prix unitaires personnalisés et connexion Google optionnelle + synchronisation Cloud Firestore.

## Compilation et Publication Cloud

Toutes les compilations, Spotless, Detekt, Android Lint, tests UI Compose avec Robolectric, minification R8 stricte, vérifications d'alignement 16 Ko, flux E2E KVM Maestro et vérification des AAB signés s'exécutent sur GitHub Actions.

- **Politique de Confidentialité**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Développeur**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
