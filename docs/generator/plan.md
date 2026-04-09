# Implementation Plan

## 1. 구현 목표
- 저장 기능을 백엔드 상태 기반으로 리팩터링해 선별 목록, 저장, 저장 목록 확인 흐름을 서비스 기능으로 완성한다.

## 2. 대응하는 플래너 계획
- `핵심 사용자 행동`
  선별된 목록 보기, 필요한 아티클 저장, 저장 목록 다시 보기
- `필수 기능`
  선별된 AI 아티클 목록, 아티클 기본 정보 표시, 저장 기능, 저장 목록 확인 기능
- `제약 조건`
  MVP 범위를 유지하고 플래너 의도 밖의 기능을 추가하지 않는다.

## 3. 수정 대상 파일
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/Article.java`
  저장 상태 필드 추가
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/ArticleRepository.java`
  선별 목록/저장 목록 조회 메서드 추가
- `backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java`
  조회, 저장, 저장 해제 API 구현
- `backend/ai-daily-news/src/test/java/aidailynews/backend/api/ArticleControllerTest.java`
  저장 관련 API 테스트 추가
- `frontend/src/App.tsx`
  서버 상태 기준 저장 흐름으로 변경
- `frontend/src/styles.css`
  기존 화면 구조 유지

## 4. 추가 대상 파일
- `backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java`
  사용자용 아티클 API
- `backend/ai-daily-news/src/test/java/aidailynews/backend/api/ArticleControllerTest.java`
  API 회귀 방지 테스트

## 5. 구현 단계
1.
   대상: 백엔드 저장 상태
   목적: 기사 저장 상태를 엔티티와 조회 계층에 반영한다.
   완료 조건: 저장 목록과 저장 상태 변경이 서버에서 처리된다.

2.
   대상: 사용자 API
   목적: 선별 목록 조회, 저장 목록 조회, 저장/저장 해제 API를 노출한다.
   완료 조건: 프런트가 서버 API만으로 핵심 사용자 행동을 수행한다.

3.
   대상: 프런트 메인 화면
   목적: 로컬 저장소 의존을 제거하고 서버 상태 기반 UI로 전환한다.
   완료 조건: 새로고침 후에도 저장 목록이 서버 상태를 반영한다.

4.
   대상: 검증 및 기록
   목적: 테스트/빌드 결과와 남은 limitation을 문서화한다.
   완료 조건: `execution.md`에 evaluator가 판단 가능한 근거가 남는다.

## 6. 테스트 계획
- `ArticleControllerTest`로 목록 조회, 저장 목록 조회, 저장/저장 해제 응답 확인
- 기존 `DailyDigestServiceTest` 포함 백엔드 테스트 재실행
- 프런트는 가능 시 build 실행

## 7. 검증 계획
- 백엔드: `test`, `build`
- 프런트: `build`
- 수동 검증:
  선별된 목록이 보이는지
  저장 후 저장 목록에 나타나는지
  새로고침 후에도 저장 목록이 유지되는지

## 8. 위험 통제
- 저장 상태는 전역 상태라 사용자별 저장 기능은 아니다.
- `출처`, `주제`, `난이도`는 규칙 기반 파생이라 정확성 한계가 있다.
- 프런트 검증은 Node/npm 경로 확보 여부에 영향을 받는다.

## 9. 구현 보류 사항
- 사용자별 저장
- 개인화 추천
- 고급 필터/정렬
- 검색
- 메모/읽음 상태/진도 관리
