# Execution

## 1. 수행 요약
- 저장 기능을 프런트 로컬 저장소에서 백엔드 저장 상태로 옮겼다.
- 선별 목록 조회, 저장 목록 조회, 저장/저장 해제 API를 추가했다.
- 프런트 메인 화면이 서버 상태를 기준으로 저장 목록을 보여주도록 리팩터링했다.
- 프런트 build 검증까지 완료했다.

## 2. 변경 파일
- 수정한 파일
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/Article.java`
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/ArticleRepository.java`
- `frontend/src/App.tsx`
- `frontend/src/styles.css`
- `docs/generator/research.md`
- `docs/generator/plan.md`
- 추가한 파일
- `backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java`
- `backend/ai-daily-news/src/test/java/aidailynews/backend/api/ArticleControllerTest.java`
- `frontend/src/vite-env.d.ts`
- `docs/generator/execution.md`
- 삭제한 파일
- 없음

## 3. 실제 구현 내용
- `Article`에 `isSaved` 필드를 추가해 저장 상태를 DB에 유지하도록 했다.
- `ArticleRepository`에 선별 목록 조회와 저장 목록 조회 메서드를 추가했다.
- `ArticleController`에서 `GET /api/articles`, `GET /api/articles/saved`, `POST /api/articles/{id}/save`, `DELETE /api/articles/{id}/save`를 제공하도록 구현했다.
- 프런트 `App.tsx`는 초기 로딩 시 선별 목록과 저장 목록을 함께 조회하고, 저장 버튼 클릭 시 서버 API를 호출해 상태를 갱신하도록 변경했다.
- `frontend/src/vite-env.d.ts`를 추가해 Vite 환경 변수 타입 오류를 해결했다.

## 4. 계획 대비 차이
- `출처`, `주제`, `난이도`는 여전히 응답 계층에서 파생한다.
- 이유는 현재 엔티티와 수집 파이프라인에 해당 필드가 없고, 플래너 문서에도 구체적인 분류 정책이 정의되지 않았기 때문이다.
- 저장 기능은 사용자별 저장이 아니라 전역 저장 상태로 구현했다.
- 이유는 플래너 문서에 사용자 식별이나 계정 범위가 정의되어 있지 않기 때문이다.

## 5. 승인 게이트 관련 기록
- 이번 구현에는 DB 스키마 변경(`Article.isSaved`), API 계약 변경(아티클 조회/저장 API 추가), 5개 이상 파일 수정이 포함된다.
- 루트 `AGENTS.md`의 승인 게이트 대상에 해당한다.
- 본 작업은 사용자가 이슈 생성 후 브랜치 이동과 구현 진행을 명시적으로 지시한 상태에서 수행했다.
- 최신 `docs/generator/plan.md`에도 저장 상태 서버 전환과 사용자 API 추가가 구현 범위로 명시되어 있다.

## 6. 테스트 결과
- 백엔드
- 실행 명령: `backend/ai-daily-news`에서 `.\gradlew.bat test build`
- 결과: pass
- 비고: `ArticleControllerTest`에서 `@MockBean` deprecation warning 1건이 출력됐다.
- 프런트
- 실행 명령: `frontend`에서 `C:\Program Files\nodejs\npm.cmd run build`
- 결과: pass
- 비고: 최초에는 `ImportMeta.env` 타입 오류가 있었고, `frontend/src/vite-env.d.ts` 추가 후 해결됐다.

## 7. 검증 결과
- formatter
- 실행하지 못함.
- 이유: 저장소에 formatter 명령이나 `docs/verification.md`가 없다.
- 리스크: 코드 스타일 일관성은 빌드/테스트 외 도구로 재확인되지 않았다.
- linter
- 실행하지 못함.
- 이유: `frontend/package.json`에 lint 스크립트가 없고, 별도 린트 설정도 확인되지 않았다.
- 리스크: 정적 규칙 기반 검사는 수행되지 않았다.
- test
- 백엔드 test: pass
- 근거: `.\gradlew.bat test build` 성공
- build
- 백엔드 build: pass
- 프런트 build: pass
- 환경 제약 기록:
- 프런트 build는 샌드박스 내부에서는 `vite/esbuild` 하위 프로세스 실행 제한으로 `spawn EPERM`이 발생했다.
- 같은 명령을 권한 상승 후 `C:\Program Files\nodejs\npm.cmd run build`로 재실행해 성공을 확인했다.
- 수동 검증
- 브라우저 수동 검증은 실행하지 못함.
- 이유: 현재 실행 환경에서 브라우저 기반 UI 상호작용 검증을 수행하지 않았다.
- 대체 근거:
- 백엔드 API 테스트로 목록 조회, 저장 목록 조회, 저장/저장 해제 응답을 확인했다.
- 프런트 build 통과로 타입/번들 수준 무결성을 확인했다.
- 플래너 verification 대응
- 선별된 아티클 목록 조회 API를 구현했다.
- 저장/저장 해제 기능을 서버 상태 기준으로 구현했다.
- 저장 목록 확인 API와 화면 흐름을 구현했다.

## 8. 남은 제한 사항
- 저장 상태는 전역 상태이며 사용자별 저장 기능은 아니다.
- `출처`, `주제`, `난이도`는 규칙 기반 파생이므로 운영 정책과 차이가 날 수 있다.
- 선별 목록이 비어 있으면 기존 다이제스트 파이프라인 실행이 필요하다.
- formatter, linter, 브라우저 수동 검증은 저장소/환경 제약으로 완료하지 못했다.

## 9. 최종 상태
- 부분 완료
