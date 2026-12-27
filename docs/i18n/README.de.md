# StudSheet (`com.northfield.studsheet`)

**Gipskartonplatten, Spachtelmasse, Fugenband und Holz-/Metallständer in Sekundenschnelle.**

StudSheet ist eine maßgeschneiderte, kommerzielle Android-App für Trockenbauer, Spachtler, Ständerwerker und Generalunternehmer, entwickelt mit Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) und mandantenbasierter Cloud Firestore-Synchronisierung.

## Hauptfunktionen

- **100% Offline Kostenlos-Stufe**: Kein Anmeldezwang, keine Werbung, sofortige raumbezogene Gipskartonplatten-Zählung (`4x8`, `4x9`, `4x10`, `4x12`) mit horizontaler vs. vertikaler Montageoptimierung und Öffnungsabzug.
- **Interaktives Wandansichts-Raster**: Tippen Sie direkt auf das skalierte Plangitter, um Türen und Fenster mit `16"`/`24"` Achsabstand und versetzten Plattenstößen zu platzieren oder zu inspizieren.
- **USG Qualitätsstufe 1–5 Berechnungen**: Spachtelmasse-Eimer (`4.5 gal`), Papier-/Gewebebandrollen, Eckschutzprofile (`8/10/12 Fuß`) und Schnellbauschrauben-Zählung (`~1.25/Quadratfuß`).
- **Holz- und Metallständerwerk**: `2x4`/`2x6` Holz- und `3-5/8"`/`6"` (`25ga`/`20ga`) Metallprofile inklusive Bodenschienen/Rähme, King/Jack/Cripple-Ständer und Sturzholz.
- **Native Android-Superkräfte**: Statische App-Verknüpfungen (*Neuer Trockenbau-Raum*, *Metallständerwand*, *Spachtel- & Fugenbandprüfung*), CSV-Freigabe-Import und ein Jetpack Glance Startbildschirm-Widget.
- **Pro-Stufe (Google Play Billing v8)**: Multimodaler KI-Grundriss- & Wandfoto-Extractor (`gemini-2.5-flash`), kundenspezifische Angebots-PDFs mit Logo, benutzerdefinierte Einheitspreislisten und optionale Google-Anmeldung + Firestore-Synchronisierung.

## Cloud-Build & Release

Alle Builds, Spotless, Detekt, Android Lint, Robolectric Compose UI-Tests, R8 Full-Mode-Shrinking, 16-KB-Ausrichtungsprüfungen, KVM Maestro E2E-Abläufe und signierte AAB-Verifizierungen laufen auf GitHub Actions.

- **Datenschutzbestimmungen**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Entwickler**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
