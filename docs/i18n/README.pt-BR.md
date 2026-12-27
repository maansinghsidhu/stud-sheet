# StudSheet (`com.northfield.studsheet`)

**Placas de drywall, massa, fita e montantes de madeira/metal em segundos.**

O StudSheet é um aplicativo Android de nível comercial projetado para instaladores de drywall, calafetadores, montadores de estrutura e empreiteiros gerais usando Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`) e sincronização no Cloud Firestore com escopo por locatário.

## Principais Recursos

- **Versão Gratuita 100% Offline**: Zero barreiras de login, zero anúncios, contagem instantânea de chapas de drywall por cômodo (`4x8`, `4x9`, `4x10`, `4x12`) com otimização de montagem horizontal vs. vertical e dedução de aberturas.
- **Grade Interativa de Elevação de Paredes**: Toque diretamente na grade do projeto em escala para posicionar ou inspecionar portas e janelas com modulação de `16"`/`24"` e juntas de chapas alternadas.
- **Matemática de Acabamento USG Nível 1–5**: Baldes de massa para juntas (`4.5 gal`), rolos de fita de papel/malha, cantoneiras de `8/10/12 pés` e contagem de parafusos para drywall (`~1.25/pé quadrado`).
- **Estrutura de Montantes de Madeira e Metal**: Perfis de madeira `2x4`/`2x6` e metálicos `3-5/8"`/`6"` (`25ga`/`20ga`), incluindo guias/trilhos, montantes king/jack/cripple e madeira para vergas.
- **Superpoderes Nativos do Android**: Atalhos estáticos (*Novo cômodo em drywall*, *Parede de montantes metálicos*, *Verificação de massa e fita*), importação por compartilhamento de CSV e um Widget de Tela Inicial com Jetpack Glance.
- **Nível Pro (Google Play Billing v8)**: Extrador multimodal de plantas e fotos de paredes com IA (`gemini-2.5-flash`), propostas de orçamento comerciais em PDF com marca personalizada, tabelas de preços unitários personalizadas e login opcional com o Google + sincronização com o Firestore.

## Compilação e Lançamento na Nuvem

Todas as compilações, Spotless, Detekt, Android Lint, testes de UI de Compose com Robolectric, redução estrita com R8, verificações de alinhamento de 16 KB, fluxos E2E do KVM Maestro e verificação de AAB assinados são executados no GitHub Actions.

- **Política de Privacidade**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **Desenvolvedor**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
