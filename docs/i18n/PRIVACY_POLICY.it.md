# Informativa sulla privacy — StudSheet (`com.northfield.studsheet`)

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**URL della normativa online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Funzionamento Offline (Local-First)
StudSheet funziona al 100% offline per impostazione predefinita. Tutti i computi metrici di cartongesso, le aperture, i calcoli della struttura, i listini prezzi unitari e le cronologie dei cantieri sono memorizzati localmente sul vostro dispositivo in Room SQLite e Android DataStore. Non richiediamo la registrazione di un account e StudSheet non contiene SDK pubblicitari o tracker di analisi di terze parti.

## 2. Accesso Google Opzionale e Sincronizzazione Cloud (Pro)
Se scegliete di effettuare l'accesso tramite Google Credential Manager per sincronizzare i progetti tra più dispositivi, StudSheet si autentica utilizzando Firebase Identity Platform (tenant `stud-sheet-wo23f`) e archivia esclusivamente i vostri record di computo sincronizzati sotto il vostro percorso privato `users/{uid}` in Cloud Firestore (`stud-sheet`). Potete uscire in qualsiasi momento, lasciando intatti i vostri dati locali.

## 3. Estrazione Opzionale di Piante e Foto Pareti con IA (Pro)
Quando selezionate una pianta o una foto di parete intelaiata tramite il selettore foto Android senza permessi (`PickVisualMedia`), StudSheet invia solo quell'immagine selezionata a Firebase AI Logic (`gemini-2.5-flash`) per estrarre le dimensioni delle stanze e le aperture. StudSheet non richiede permessi estesi come `READ_MEDIA_IMAGES` o `CAMERA`.

## 4. Fatturazione Google Play
Gli abbonamenti in-app e gli sblocchi a vita sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dati della vostra carta di pagamento.

## 5. Contatti e Cancellazione dei Dati
Per richiedere la cancellazione dei dati cloud sincronizzati o per domande sulla privacy, contattare `maanindersinghsidhu@gmail.com`.
