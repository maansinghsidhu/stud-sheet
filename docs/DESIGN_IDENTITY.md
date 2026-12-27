# StudSheet (`com.northfield.studsheet`) — Design Identity & Craft Blueprint

## 1. Visual Archetype: **Blueprint Chalkboard Grid**
StudSheet is engineered as a crisp architectural drafting and framing workbench for drywall hangers, tapers, framers, and estimators. It avoids generic Material purple templates in favor of a calibrated blueprint-and-chalkboard layout with precision hairline grid lines, copper-amber callout tags, and high-legibility tabular numbers (`tnum`).

## 2. Navigation Paradigm: **Matrix Grid Workbench**
- **Top Workbench Header**: Persistent job selector chip, quick-add room action, and a live 4-cell summary matrix (`Sheets`, `Mud Gal`, `Studs`, `Est. Cost`) rendered in tabular `IBM Plex Mono`.
- **4-Mode Adaptive Switcher** (Bottom Navigation Bar on compact phones; `NavigationRail` on medium/expanded tablets & foldables):
  1. **Board & Grid (`takeoff`)**: Interactive Wall & Ceiling Elevation Grid Canvas + room dimensions + sheet size (`4x8`, `4x9`, `4x10`, `4x12`) + hang optimization (`Horizontal`, `Vertical`, `Auto`) + opening deduction threshold + tap-to-place rough openings.
  2. **Framing (`framing`)**: `16"` / `24"` O.C. wood (`2x4`, `2x6`) and steel (`3-5/8"` `25ga/20ga`, `6"` `20ga`) stud framing matrix with single/double top plates, bottom track, king/jack studs, cripples, and header lumber.
  3. **Mud & Finish (`finish`)**: USG Finish Level 1–5 selector with joint compound buckets, paper/mesh tape rolls, 8/10/12 ft corner bead sticks, coarse/fine screws (~1.25/sq ft), and instant Clipboard, CSV, JSON, and Pro PDF Bid Proposal export.
  4. **Pro & Sync (`pro_hub`)**: Firebase AI Logic (`gemini-2.5-flash`) floorplan/wall-photo extractor via zero-permission Photo Picker, optional Google Credential Manager + Identity Platform tenant cloud sync, custom unit price book, Play Billing v8 Pro unlock (`$4.99/mo`, `$32.99/yr`, `$54.99` lifetime), and Material You dynamic color toggle.

## 3. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
| Token | Light Mode | Dark Mode | Contrast Intent |
| --- | --- | --- | --- |
| `background` / `surface` | `#F5F7FA` | `#111821` | Draft paper light / chalkboard slate dark |
| `surfaceContainer` | `#FFFFFF` | `#1A2431` | Elevated takeoff matrix cells |
| `surfaceVariant` | `#E6ECF4` | `#222E3D` | Blueprint grid header & subtle dividers |
| `onSurface` | `#0F1724` | `#F0F4F8` | Primary ink (`> 14:1` contrast) |
| `onSurfaceVariant` | `#3B495E` | `#B8C5D6` | Secondary labels (`> 7.5:1` contrast) |
| `primary` | `#0F62FE` | `#6FA8FF` | Cobalt blueprint accent (`>= 5.1:1` on surface) |
| `onPrimary` | `#FFFFFF` | `#091E3A` | High-contrast text inside primary buttons |
| `primaryContainer` | `#DCE8FF` | `#0F47B8` | Highlighted active metric chip |
| `onPrimaryContainer` | `#0A2E75` | `#FFFFFF` | `> 6.5:1` on primaryContainer |
| `secondary` | `#A84F05` | `#E67E22` | Amber framing/stud callout (`>= 5.3:1` on surface) |
| `onSecondary` | `#FFFFFF` | `#1A1004` | Crisp badge foreground |
| `secondaryContainer` | `#FDE8D4` | `#592B04` | Opening & stud highlight container |
| `onSecondaryContainer` | `#4E2300` | `#FFE3C7` | `> 8:1` on secondaryContainer |
| `tertiary` | `#0E6B5B` | `#4FD1B8` | Finish level & pass indicator (`>= 5.6:1`) |
| `error` | `#B42318` | `#FF8A80` | Validation & warning states (`>= 5.5:1`) |

- **Material You Dynamic Color**: Exposed as an optional toggle in Settings (default `false` so StudSheet's signature Blueprint Chalkboard Grid identity leads on first launch and Play Store screenshots).

## 4. Typography Pairing
- **Display & Body**: `Plus Jakarta Sans` (bundled OFL variable weight font in `res/font/plus_jakarta_sans_regular.ttf`).
- **Numeric Metrics & Blueprint Callouts**: `IBM Plex Mono` (`res/font/ibm_plex_mono_*.ttf`) with `fontFeatureSettings = "tnum"` on all sheet counts, stud counts, mud gallons, currency totals, and dimension labels.

## 5. Signature Compose `Canvas` & Haptics
- **`WallElevationGridCanvas`**: Interactive blueprint grid rendering `16"`/`24"` O.C. stud bays, double top plate / bottom track lines, staggered `4x8`–`4x12` drywall sheets (horizontal vs vertical hang), screw grid dots, and interactive tap-to-place/select door & window rough openings with king/jack stud markers.
- **Tactile Feedback**: `HapticFeedbackType.TextHandleMove` when toggling hang orientation, finish levels, or placing openings; `HapticFeedbackType.LongPress` when deleting or resetting items.

## 6. Native Android Superpowers
1. **App Shortcuts (`res/xml/shortcuts.xml`)**: *New Drywall Room*, *Metal Stud Wall*, and *Mud & Tape Check* deep-linking directly into the active workbench mode.
2. **Android Share Target (`ACTION_SEND` / `ACTION_VIEW`)**: Import CSV room dimension tables (`Room,LengthFt,WidthFt,CeilingFt,Openings`) directly from Files, Sheets, or email into the active job.
3. **Jetpack Glance Home Screen Widget (`StudSheetGlanceWidget`)**: Displays live active job room count, sheets, mud gallons, and stud count on the home screen.

## 7. Accessibility & Polish Standards
- Edge-to-edge (`enableEdgeToEdge()`) with safe `WindowInsets` on all scaffolds, sheets, and dialogs.
- Minimum `48.dp` touch targets on every chip, button, icon button, and canvas toolbar control.
- Full `150%` `fontScale` resilience via scrollable layouts, flexible row wrapping (`FlowRow`), and zero fixed-height text clipping.
- Root `Modifier.semantics { testTagsAsResourceId = true }` with deterministic `Modifier.testTag(...)` hooks for Maestro E2E verification.
