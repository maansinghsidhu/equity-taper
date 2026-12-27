# EquityTaper 개인 정보 보호 정책

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD (`89 Queens Head Road, Birmingham, UK`)  
**연락처:** `maanindersinghsidhu@gmail.com`

## 1. 핵심 프라이버시 아키텍처 (오프라인 우선)
EquityTaper는 **오프라인 우선 모기지 상각, 상환 및 리파이낸싱 손익분기점 작업대**로 설계되었습니다. 핵심 재무 계산, 상각 일정, 일시상각 재조정, PMI 종료 예측, CSV 내보내기 및 브랜드 PDF 보고서는 **기기에서 100% 로컬로** 실행됩니다.

- EquityTaper는 계정 생성이나 은행 자격 증명을 요구하지 **않습니다**.
- 모든 모기지 프로필, 일시상각 이벤트 및 리파이낸싱 시나리오는 암호화된 로컬 Room 데이터베이스 및 Jetpack DataStore 환경 설정 내의 기기에 안전하게 저장됩니다.
- 암호화되지 않은 안드로이드 자동 백업(Android Auto Backup)에는 로컬 Room 모기지 데이터베이스가 제외됩니다.

## 2. 선택적 클라우드 기능 및 타사 서비스
네트워크 요청은 선택적 온라인 기능을 명시적으로 호출할 때만 발생합니다:

1. **선택적 다기기 클라우드 동기화 (Pro):** Google Credential Manager(`Google 로그인`)를 사용하여 로그인하고 **클라우드 동기화**를 탭하면, EquityTaper는 격리된 Firebase Identity Platform 테넌트(`equity-taper-56ejh`)를 통해 인증하고 이름이 지정된 Cloud Firestore 데이터베이스(`equity-taper`) 내에 암호화된 사용자 지정 모기지 JSON 문서를 저장합니다. 인증된 계정만이 테넌트가 격리된 레코드를 읽거나 삭제할 수 있습니다.
2. **선택적 Gemini 2.5 Flash 최종 결산 명세서 파서 (Pro):** **약관 추출** 또는 **사진 선택**을 탭하면, 텍스트 또는 선택한 이미지가 Firebase AI Logic을 통해 Google의 Gemini 2.5 Flash 모델로 TLS를 통해 전송되며, 이는 구조화된 원금, APR, 에스크로, PMI, 대출 개시 및 마감 비용 수치를 기기로 다시 파싱하는 목적으로만 사용됩니다.
3. **Google Play 빌링:** 인앱 구독(`equitytaper_pro_monthly`, `equitytaper_pro_yearly`) 및 평생 잠금 해제(`equitytaper_pro_lifetime`)는 Google Play 빌링을 통해서만 엄격하게 처리됩니다. Northfield Software LTD는 사용자의 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 3. 광고 없음 및 행동 추적 없음
EquityTaper에는 **제3자 광고 SDK가 전혀 없으며**, 앱 간 추적 식별자 및 숨겨진 텔레메트리 수집기가 없습니다.

## 4. 데이터 내보내기, 보관 및 삭제
- **내보내기:** 언제든지 상각 일정을 CSV/PDF로 내보내거나 작업대를 로컬 JSON으로 백업할 수 있습니다.
- **삭제:** 기기에서 대출을 삭제하면 해당 일정과 리파이낸싱 견적이 즉시 제거됩니다. EquityTaper를 제거하면 모든 로컬 Room 및 DataStore 데이터가 지워집니다. 선택적 클라우드 동기화 레코드의 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.

## 5. 문의하기
개인 정보 보호와 관련하여 질문이 있으신 경우 **Northfield Software LTD** (`89 Queens Head Road, Birmingham, UK`)의 `maanindersinghsidhu@gmail.com`으로 연락해 주시기 바랍니다.
