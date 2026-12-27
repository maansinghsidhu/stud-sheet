# StudSheet (`com.northfield.studsheet`)

**Placas de yeso laminado, masilla, cinta y perfilería de madera/metal en segundos.**

StudSheet es una aplicación Android de categoría comercial diseñada específicamente para instaladores de pladur, encintadores, montadores de perfilería y contratistas generales. Utiliza Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) y sincronización en Cloud Firestore con alcance por inquilino.

## Capacidades Principales

- **Versión Gratuita 100% Offline**: Sin muro de inicio de sesión, sin anuncios, conteo instantáneo de placas de pladur por habitación (`4x8`, `4x9`, `4x10`, `4x12`) con optimización de montaje horizontal frente a vertical y deducción de huecos.
- **Cuadrícula Interactiva de Elevación de Pared**: Toca directamente sobre la cuadrícula del plano a escala para colocar o inspeccionar puertas y ventanas con líneas de modulación a `16"`/`24"` y juntas de placas alternadas.
- **Matemáticas de Acabado USG Nivel 1–5**: Cubos de masilla para juntas (`4.5 gal`), rollos de cinta de papel/malla, esquineros de `8/10/12 pies` y conteo de tornillos para pladur (`~1.25/pie cuadrado`).
- **Estructura de Montantes de Madera y Metal**: Perfiles de madera `2x4`/`2x6` y metálicos `3-5/8"`/`6"` (`25ga`/`20ga`), incluyendo soleras/guías, montantes king/jack/cripple y madera para dinteles.
- **Superpoderes Nativos de Android**: Accesos directos estáticos (*Nueva habitación de pladur*, *Pared de montantes metálicos*, *Control de masilla y cinta*), importación mediante objetivo de compartir CSV y un widget de pantalla de inicio con Jetpack Glance.
- **Nivel Pro (Google Play Billing v8)**: Extractor multimodal de planos y fotos de paredes con IA (`gemini-2.5-flash`), propuestas de ofertas comerciales en PDF con marca personalizada, listas de precios unitarios personalizadas y inicio de sesión opcional con Google + sincronización con Firestore.

## Compilación y Lanzamiento en la Nube

Todas las compilaciones, Spotless, Detekt, Android Lint, pruebas de UI de Compose con Robolectric, reducción estricta con R8, comprobaciones de alineación de 16 KB, flujos E2E de KVM Maestro y verificación de AAB firmados se ejecutan en GitHub Actions.

- **Política de Privacidad**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Desarrollador**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
