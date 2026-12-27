# StudSheet (`com.northfield.studsheet`)

**Lastre in cartongesso, stucco, nastro e montanti in legno/metallo in pochi secondi.**

StudSheet è un'applicazione Android di livello commerciale progettata per cartongessisti, stuccatori, montatori di strutture e appaltatori generali, realizzata con Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) e sincronizzazione Cloud Firestore con ambito per tenant.

## Funzionalità Principali

- **Versione Gratuita 100% Offline**: Nessun obbligo di accesso, zero pubblicità, conteggio istantaneo delle lastre per stanza (`4x8`, `4x9`, `4x10`, `4x12`) con ottimizzazione della posa orizzontale vs verticale e detrazione delle aperture.
- **Griglia Interattiva Elevazione Parete**: Tocca direttamente sulla griglia del piano in scala per posizionare o ispezionare porte e finestre con interasse di `16"`/`24"` e giunti alternati.
- **Calcoli di Finitura USG Livello 1–5**: Secchi di stucco per giunti (`4.5 gal`), rotoli di nastro in carta/rete, paraspigoli da `8/10/12 piedi` e conteggio viti per cartongesso (`~1.25/sq ft`).
- **Struttura in Legno e Metallo**: Profili in legno `2x4`/`2x6` e metallici `3-5/8"`/`6"` (`25ga`/`20ga`), incluse guide inferiori/superiori, montanti king/jack/cripple e legname per architravi.
- **Superpoteri Nativi Android**: Collegamenti rapidi statici (*Nuova stanza in cartongesso*, *Parete in montanti metallici*, *Controllo stucco e nastro*), importazione tramite condivisione CSV e widget schermata iniziale Jetpack Glance.
- **Livello Pro (Google Play Billing v8)**: Estrattore multimodale di piante e foto pareti con IA (`gemini-2.5-flash`), proposte di offerta in PDF personalizzate con logo, listini prezzi unitari personalizzati e accesso Google opzionale + sincronizzazione Firestore.

## Compilazione e Rilascio Cloud

Tutte le compilazioni, Spotless, Detekt, Android Lint, test UI Compose con Robolectric, restrizione R8 in modalità completa, controlli di allineamento a 16 KB, flussi E2E KVM Maestro e verifica AAB firmati vengono eseguiti su GitHub Actions.

- **Informativa sulla privacy**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Sviluppatore**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
