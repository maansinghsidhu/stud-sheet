# 개인정보 처리방침 — StudSheet (`com.northfield.studsheet`)

**발효일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**온라인 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. 로컬 우선 오프라인 운영
StudSheet는 기본적으로 100% 오프라인으로 작동합니다. 모든 석고보드 견적, 거친 개구부, 프레이밍 계산, 사용자 정의 가격표 및 작업 기록은 기기의 Room SQLite 및 Android DataStore에 로컬로 저장됩니다. 계정 등록이 필요하지 않으며, StudSheet에는 광고 SDK나 타사 분석 추적기가 포함되어 있지 않습니다.

## 2. 선택적 Google 로그인 및 클라우드 팀 동기화 (Pro)
기기 간에 프로젝트를 동기화하기 위해 Google Credential Manager를 통해 로그인하기로 선택한 경우, StudSheet는 Firebase Identity Platform(테넌트 `stud-sheet-wo23f`)을 사용하여 인증하고 Cloud Firestore (`stud-sheet`)의 비공개 `users/{uid}` 경로 아래에 동기화된 견적 기록만 저장합니다. 언제든지 로그아웃할 수 있으며 로컬 데이터는 그대로 유지됩니다.

## 3. 선택적 AI 청사진 및 벽 사진 추출 (Pro)
권한 없는 안드로이드 사진 선택기 (`PickVisualMedia`)를 통해 평면도나 프레임 벽 사진을 선택하면 StudSheet는 선택한 해당 이미지만 Firebase AI Logic (`gemini-2.5-flash`)으로 전송하여 방 치수와 개구부를 추출합니다. StudSheet는 광범위한 `READ_MEDIA_IMAGES` 또는 `CAMERA` 권한을 요청하지 않습니다.

## 4. Google Play 결제
앱내 구독 및 평생 잠금 해제는 Google Play 결제에 의해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 5. 연락처 및 데이터 삭제
동기화된 클라우드 데이터 삭제를 요청하거나 개인정보 관련 문의사항이 있는 경우 `maanindersinghsidhu@gmail.com`으로 문의하세요.
