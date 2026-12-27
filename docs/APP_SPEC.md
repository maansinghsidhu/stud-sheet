# StudSheet (`stud-sheet`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #4 of 150 (Wave 1 · Position #4/30)
- **Package ID:** `com.northfield.studsheet`
- **Google Play Title (`<= 30` chars):** `StudSheet: Drywall & Framing`
- **Cluster & Pillar:** `A2` — Civil, Exterior, Concrete, Framing, Roofing & Landscape Contractors (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `stud-sheet-wo23f`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `stud-sheet`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Drywall sheet, mud, tape & wood/metal stud framing takeoff in seconds.
- **Competitor Gap Verified:** Play Store drywall and framing calculators are frequently criticized for rigid fixed-waste formulas that break on vaulted walls and custom openings, confusing all-in-one dashboards that bury mud/tape calculations, and paywalls blocking basic room summaries. StudSheet separates wall/ceiling framing and drywall boarding into a fast room-elevation matrix with exact USG finish-level mud and screw math.
- **Primary ASO Keyword:** `drywall calculator`
- **Secondary ASO Keywords:** `stud framing calculator`, `joint compound estimator`, `drywall takeoff app`, `sheetrock estimator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Matrix Grid Workbench**
- **Design Archetype:** Blueprint Chalkboard Grid
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F7FA` · Dark Surface: `#111821`
  - Primary Accent: `#0F62FE` · Secondary Accent: `#E67E22`
- **Typography Pairing:** Plus Jakarta Sans + IBM Plex Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Wall & Ceiling Elevation Grid Canvas rendering staggered 4x8/4x12 sheet seams, stud bay lines, and tap-to-place door/window rough openings
- **Native Android Superpower:** App Shortcuts (New Drywall Room, Metal Stud Wall, Mud & Tape Check) plus Android Share Target for importing CSV room dimension tables directly into a job
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Calculates 4x8, 4x9, 4x10, and 4x12 drywall board counts with horizontal vs vertical hang optimization and configurable window/door opening deductions; USG Level 1-5 joint compound gallon buckets, paper/fiberglass mesh tape rolls, corner bead sticks (8/10/12 ft), and coarse/fine screw counts (~1.25/sq ft); plus 16" or 24" O.C. wood (2x4/2x6) or steel (3-5/8"/6" 20ga/25ga) stud framing including single/double top plates, bottom track, king/jack studs, and header lumber.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline room-by-room drywall sheet, mud, tape, and wood/metal stud framing takeoff with zero login or ads
- Interactive wall-elevation grid Canvas showing staggered butt-joint sheet layout and 16"/24" O.C. stud bays
- Configurable opening-deduction threshold and USG Level 1-5 finish compound multiplier
- Instant clipboard & CSV lumber/gypsum supply house pick-list export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`studsheet_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`studsheet_pro_yearly`): `$32.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`studsheet_pro_lifetime`): `$54.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) floorplan/wall-photo to structured room framing & drywall JSON takeoff
- Multi-device cloud sync & crew backup via Firebase Auth (Google Sign-In + Identity Platform) and Named Cloud Firestore DB
- Branded client-ready PDF hanging/taping/framing bid proposal with room-by-room breakdown
- Multi-project cost history analytics, custom sheet/stud pricing books, and horizontal-vs-vertical waste optimizer matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Blueprint & Framed-Wall Photo Extractor via Firebase AI Logic (gemini-2.5-flash): pick a photo of a marked-up room floorplan or framed wall via Photo Picker to extract wall lengths, ceiling heights, and door/window rough openings into structured JSON room schedules.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/drywall_jobs`, `users/{uid}/drywall_jobs/{jobId}/rooms`, `users/{uid}/material_price_books`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-room-drywall-takeoff.yaml`
- `.maestro/02-stud-wall-opening-deduct.yaml`
- `.maestro/03-pro-ai-floorplan-import.yaml`
