# Privacy Policy — StudSheet (`com.northfield.studsheet`)

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Online Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Local-First Offline Operation
StudSheet works 100% offline by default. All drywall sheet takeoffs, rough openings, framing calculations, unit price books, and job histories are stored locally on your device in Room SQLite and Android DataStore. We do not require account registration, and StudSheet contains zero advertising SDKs or third-party analytics trackers.

## 2. Optional Google Sign-In & Cloud Crew Sync (Pro)
If you choose to sign in via Google Credential Manager to sync projects across devices, StudSheet authenticates using Firebase Identity Platform (tenant `stud-sheet-wo23f`) and stores only your synced takeoff records under your private `users/{uid}` path in Cloud Firestore (`stud-sheet`). You may sign out at any time, leaving your local data intact.

## 3. Optional AI Blueprint & Wall Photo Extraction (Pro)
When you select a floorplan or framed-wall photo via the zero-permission Android Photo Picker (`PickVisualMedia`), StudSheet sends only that selected image to Firebase AI Logic (`gemini-2.5-flash`) to extract room dimensions and rough openings. StudSheet does not request broad `READ_MEDIA_IMAGES` or `CAMERA` permissions.

## 4. Google Play Billing
In-app subscriptions and lifetime unlocks are processed exclusively by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Contact & Data Deletion
To request deletion of synced cloud data or ask privacy questions, contact `maanindersinghsidhu@gmail.com`.
