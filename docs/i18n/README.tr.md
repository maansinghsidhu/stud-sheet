# StudSheet (`com.northfield.studsheet`)

**Saniyeler içinde alçıpan levha, derz dolgu macunu, bant ve ahşap/metal dikme metrajı.**

StudSheet, Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) ve kiracı kapsamlı Cloud Firestore senk. kullanarak alçıpan ustaları, derz dolgu elemanları, iskeletçiler ve genel müteahhitler için tasarlanmış ticari sınıf bir Android uygulamasıdır.

## Temel Özellikler

- **%100 Çevrimdışı Ücretsiz Sürüm**: Giriş duvarı yok, reklam yok, yatay ve dikey montaj optimizasyonu ile açıklık düşümleri dahil oda bazlı anında alçıpan levha sayımı (`4x8`, `4x9`, `4x10`, `4x12`).
- **İnteraktif Duvar Kesiti Plan Izgarası**: Kapı ve pencereleri `16"`/`24"` aks aralığı ve alternatifli levha derzleriyle yerleştirmek veya incelemek için ölçekli plan ızgarasına doğrudan dokunun.
- **USG Seviye 1–5 Bitiş Matematiği**: Derz dolgu macunu kovaları (`4.5 gal`), kağıt/file bant ruloları, `8/10/12 fit` köşe profilleri ve alçıpan vida sayımı (`~1.25/fit kare`).
- **Ahşap ve Metal Dikme İskeleti**: Taban/tavan profilleri, king/jack/cripple dikmeleri ve lento kerestesini içeren `2x4`/`2x6` ahşap ve `3-5/8"`/`6"` (`25ga`/`20ga`) metal iskelet.
- **Yerel Android Süper Güçleri**: Statik Uygulama Kısayolları (*Yeni Alçıpan Odası*, *Metal Dikme Duvarı*, *Alçı ve Derz Bandı Kontrolü*), CSV paylaşım hedefi içe aktarımı ve bir Jetpack Glance Ana Ekran Widget'ı.
- **Pro Sürüm (Google Play Billing v8)**: Yapay zeka destekli kat planı ve duvar fotoğrafları çıkarıcı (`gemini-2.5-flash`), logolu özelleştirilmiş müşteri teklif PDF'leri, özel birim fiyat listeleri ve isteğe bağlı Google ile giriş + Firestore senkronizasyonu.

## Bulut Derleme ve Dağıtım

Tüm derlemeler, Spotless, Detekt, Android Lint, Robolectric Compose UI testleri, R8 tam mod sıkıştırma, 16 KB hizalama kontrolleri, KVM Maestro E2E akışları ve imzalı AAB doğrulaması GitHub Actions üzerinde çalıştırılır.

- **Gizlilik Politikası**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Geliştirici**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
