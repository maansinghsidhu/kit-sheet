# 프라이버시 정책 — KitSheet

**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**패키지:** `com.northfield.kitsheet`  
**시행일:** 2026년 12월 28일

## 1. 오프라인 우선 저장소
KitSheet은 Android Room과 DataStore를 사용하여 펠리컨 케이스 인벤토리, 장비 시리얼 번호, 일당 요율, 촬영 콜시트를 기기에 로컬로 저장합니다. 핵심 기능을 사용하는 데 계정이나 로그인이 필요하지 않습니다.

## 2. 카메라 권한
`android.permission.CAMERA`는 앱 내 시리얼 및 케이스 스캐너를 열어 장비 라벨나 케이스 내부를 촬영할 때만 독점적으로 사용됩니다. Pro 모드에서 Gemini AI 분석을 명시적으로 실행하지 않는 한 사진이 업로드되지 않습니다.

## 3. 선택적 클라우드 동기화 및 Gemini AI (Pro)
Pro 설정에서 Google 로그인을 선택하면 데이터는 Firebase Identity Platform (`kit-sheet-mjbgx`)을 통해 인증되며 Cloud Firestore (`kit-sheet`)의 개인 사용자 레코드에만 동기화됩니다. Gemini AI 브리프 또는 케이스 사진 추출을 사용할 때, 제출된 텍스트나 이미지는 구조화된 콜시트 또는 시리얼 데이터를 반환할 목적으로만 Firebase AI Logic (`gemini-2.5-flash`)을 통해 처리됩니다.

## 4. 구매 및 광고
인앱 구독 및 평생 이용권은 Google Play Billing을 통해 안전하게 처리됩니다. KitSheet에는 **제3자 광고 SDK가 전혀 포함되어 있지 않으며** **행동 추적이 없습니다**.

## 5. 연락처 및 데이터 삭제
클라우드 동기화된 레코드의 삭제를 요청하거나 개인정보 관련 문의가 있으신 경우 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.
