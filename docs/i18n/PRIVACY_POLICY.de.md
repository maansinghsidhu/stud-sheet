# Datenschutzbestimmungen — StudSheet (`com.northfield.studsheet`)

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Anschrift:** 89 Queens Head Road, Birmingham, Großbritannien  
**Online-Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Lokaler Offline-Betrieb (Local-First)
StudSheet funktioniert standardmäßig zu 100 % offline. Alle Gipskarton-Materialermittlungen, Öffnungen, Ständerwerksberechnungen, Einheitspreislisten und Projekthistorien werden lokal auf Ihrem Gerät in Room SQLite und Android DataStore gespeichert. Wir erfordern keine Kontoregistrierung und StudSheet enthält keinerlei Werbe-SDKs oder Tracking-Analysetools von Drittanbietern.

## 2. Optionale Google-Anmeldung & Cloud-Synchronisierung (Pro)
Wenn Sie sich über den Google Credential Manager anmelden, um Projekte geräteübergreifend zu synchronisieren, authentifiziert sich StudSheet über die Firebase Identity Platform (Mandant `stud-sheet-wo23f`) und speichert ausschließlich Ihre synchronisierten Materialermittlungsdaten unter Ihrem privaten Pfad `users/{uid}` in Cloud Firestore (`stud-sheet`). Sie können sich jederzeit abmelden; Ihre lokalen Daten bleiben dabei intakt.

## 3. Optionaler KI-Grundriss- & Wandfoto-Extractor (Pro)
Wenn Sie einen Grundriss oder ein Foto einer Ständerwand über die berechtigungsfreie Android-Fotoverwaltung (`PickVisualMedia`) auswählen, sendet StudSheet nur dieses ausgewählte Bild an Firebase AI Logic (`gemini-2.5-flash`), um Raummaße und Öffnungen zu extrahieren. StudSheet fordert keine erweiterten Berechtigungen wie `READ_MEDIA_IMAGES` oder `CAMERA` an.

## 4. Google Play Abrechnung
In-App-Abonnements und lebenslange Freischaltungen werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Zahlungskartendaten.

## 5. Kontakt & Datenlöschung
Um die Löschung von synchronisierten Cloud-Daten zu beantragen oder datenschutzrechtliche Fragen zu stellen, kontaktieren Sie `maanindersinghsidhu@gmail.com`.
