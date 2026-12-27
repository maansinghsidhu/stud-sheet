# StudSheet (`com.northfield.studsheet`)

**Drywall sheet, mud, tape & wood/metal stud framing takeoff in seconds.**

StudSheet is a bespoke, commercial-grade Android estimator built for drywall hangers, tapers, framers, and general contractors using Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`), and tenant-scoped Cloud Firestore sync.

## Key Capabilities

- **100% Offline Free Tier**: Zero login wall, zero ads, instant room-by-room drywall board counts (`4x8`, `4x9`, `4x10`, `4x12`) with horizontal vs. vertical hang optimization and opening deductions.
- **Interactive Wall Elevation Grid Canvas**: Tap directly on the scaled blueprint grid to place or inspect doors and windows with `16"`/`24"` O.C. stud bay lines and staggered sheet seams.
- **USG Level 1–5 Finish Math**: Joint compound gallon buckets (`4.5 gal`), paper/mesh tape rolls, `8/10/12 ft` corner bead sticks, and coarse/fine drywall screw counts (`~1.25/sq ft`).
- **Wood & Metal Stud Framing**: `2x4`/`2x6` wood and `3-5/8"`/`6"` (`25ga`/`20ga`) steel framing including plates/tracks, king/jack/cripple studs, and header lumber.
- **Native Android Superpowers**: Static App Shortcuts (*New Drywall Room*, *Metal Stud Wall*, *Mud & Tape Check*), CSV Share Target import, and a Jetpack Glance Home Screen Widget.
- **Pro Tier (Google Play Billing v8)**: Multimodal AI Floorplan & Framed-Wall Photo Extractor (`gemini-2.5-flash`), branded client PDF bid proposals, custom unit price books, and optional multi-device Google Sign-In + Firestore sync.

## Cloud Build & Release

All builds, Spotless, Detekt, Android Lint, Robolectric Compose UI tests, R8 full-mode shrinking, 16 KB alignment checks, KVM Maestro E2E flows, and signed Play AAB verification run on GitHub Actions.

- **Privacy Policy**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Developer**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
