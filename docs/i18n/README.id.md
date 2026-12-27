# StudSheet (`com.northfield.studsheet`)

**Penghitungan lembar drywall, kompon, pita, & rangka stud kayu/logam dalam hitungan detik.**

StudSheet adalah aplikator estimasi Android kelas komersial khusus yang dibangun untuk tukang drywall, taper, framer, dan kontraktor umum menggunakan Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`), dan sinkronisasi Cloud Firestore berbasis tenant.

## Fitur Utama

- **Tingkat Gratis 100% Offline**: Tanpa dinding login, tanpa iklan, jumlah lembar drywall per ruangan (`4x8`, `4x9`, `4x10`, `4x12`) instan dengan optimasi pemasangan horizontal vs vertikal dan pengurangan bukaan.
- **Kanvas Grid Elevasi Dinding Interaktif**: Ketuk langsung pada grid cetak biru berskala untuk menempatkan atau memeriksa pintu dan jendela dengan garis bay stud `16"`/`24"` O.C. dan sambungan lembar berselang-seling.
- **Matematika Finishing USG Level 1–5**: Ember galon kompon sambungan (`4.5 gal`), gulungan pita kertas/mesh, batang corner bead `8/10/12 kaki`, dan jumlah sekrup drywall kasar/halus (`~1.25/sq ft`).
- **Rangka Stud Kayu & Logam**: Rangka baja `2x4`/`2x6` kayu dan `3-5/8"`/`6"` (`25ga`/`20ga`) termasuk plat/track, king/jack/cripple stud, dan kayu header.
- **Superpower Android Native**: Pintasan Aplikasi Statis (*Ruangan Drywall Baru*, *Dinding Stud Logam*, *Cek Kompon & Pita*), impor target berbagi CSV, dan Widget Layar Utama Jetpack Glance.
- **Tingkat Pro (Google Play Billing v8)**: Ekstraktor Foto Denah & Dinding Berbingkai AI Multimodal (`gemini-2.5-flash`), proposal penawaran PDF klien bermerek, buku harga satuan kustom, dan login Google multi-perangkat opsional + sinkronisasi Firestore.

## Build & Rilis Cloud

Semua build, Spotless, Detekt, Android Lint, uji UI Robolectric Compose, pengecilan mode penuh R8, pemeriksaan perataan 16 KB, alur KVM Maestro E2E, dan verifikasi Play AAB yang ditandatangani berjalan di GitHub Actions.

- **Kebijakan Privasi**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Pengembang**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
