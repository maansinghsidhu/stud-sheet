# StudSheet (`com.northfield.studsheet`)

**몇 초 만에 석고보드, 퍼티, 테이프, 목재/경량 스터드 프레이밍 견적 산출.**

StudSheet는 Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`), 테น덤 범위 Cloud Firestore 동기화를 사용하여 건식벽체 시공자, 퍼티 작업자, 목수 및 종합 건설업체를 위해 구축된 맞춤형 상용 등급 안드로이드 견적 앱입니다.

## 주요 기능

- **100% 오프라인 무료 등급**: 로그인 벽 없음, 광고 없음, 수평 대 수직 부착 최적화 및 개구부 공제가 포함된 방별 석고보드 장수(`4x8`, `4x9`, `4x10`, `4x12`) 즉시 집계.
- **대화형 벽면 입면도 그리드 캔버스**: 크기 조정된 청사진 그리드를 직접 탭하여 문과 창문을 배치하거나 검사. `16인치`/`24인치` O.C. 스터드 간격 및 엇갈린 보드 이음새 지원.
- **USG 레벨 1~5 마감 산출**: 조인트 컴파운드(갤런 버킷 `4.5 gal`), 종이/메쉬 테이프, `8/10/12피트` 코너 비드, 거친/고운 석고보드 나사 수량 산출 (`~1.25/sq ft`).
- **목재 및 경량 스터드 프레이밍**: `2x4`/`2x6` 목재 및 `3-5/8인치`/`6인치` (`25ga`/`20ga`) 철골 프레이밍 (플레이트/트랙, 킹/잭/크리플 스터드, 헤더 목재 포함).
- **네이티브 안드로이드 슈퍼파워**: 정적 앱 바로가기(*새 석고보드 방*, *경량 스터드 벽*, *퍼티 & 테이프 점검*), CSV 공유 대상 가져오기, Jetpack Glance 홈 화면 위젯.
- **프로 등급 (Google Play Billing v8)**: 멀티모달 AI 평면도 및 프레임 벽 사진 추출기 (`gemini-2.5-flash`), 브랜드화된 클라이언트 견적 PDF 제안서, 사용자 정의 단판 가격표, 선택적 멀티기기 Google 로그인 + Firestore 동기화.

## 클라우드 빌드 및 릴리스

모든 빌드, Spotless, Detekt, Android Lint, Robolectric Compose UI 테스트, R8 풀모드 압축, 16 KB 정렬 검사, KVM Maestro E2E 흐름, 서명된 Play AAB 검증은 GitHub Actions에서 실행됩니다.

- **개인정보 처리방침**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **개발자**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
