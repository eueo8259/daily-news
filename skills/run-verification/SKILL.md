---
name: run-verification
description: >
  구현 완료 후 저장소 표준 검증을 실행합니다.
  "검증해줘", "테스트 돌려줘", "확인해줘", "실행해서 평가해줘", "UI까지 확인해줘",
  plan.md 구현 단계 완료 후 사용합니다. 프런트 변경이 있으면 build뿐 아니라
  Playwright 브라우저 자동화 검증까지 포함해 실행합니다.
---

# Run Verification

## Instructions

Step 1. 프로젝트 루트의 `docs/verification.md`를 우선 읽고 표준 검증 명령을 확인
- 문서가 없으면 `README`, `package.json`, `gradle`, 기존 테스트 설정을 기준으로 대체 명령을 찾는다.

Step 2. 아래 순서로 실행
1. formatter
2. linter
3. test
4. build / type-check
5. 프런트 UI 변경이 있으면 브라우저 자동화 검증

Step 3. 프런트 UI 변경 시 추가로 수행
- `frontend/package.json`에 `test:e2e`가 있으면 우선 실행한다.
- Playwright가 있으면 실제 브라우저 상호작용 결과를 검증 근거로 사용한다.
- 최소 확인 항목:
  - 첫 화면 로드
  - 주요 CTA 클릭
  - 저장/추가/삭제 같은 핵심 사용자 행동
  - 에러 상태 노출
  - 모바일 폭 접근성

Step 4. 샌드박스/권한 이슈 처리
- `vite`, `esbuild`, `playwright`, 브라우저 실행이 `spawn EPERM` 등으로 막히면
  샌드박스 제약 가능성을 먼저 의심한다.
- 이 경우 동일 명령을 권한 상승으로 재실행해 코드 문제와 환경 문제를 구분한다.
- 권한 상승 후 성공하면 결과 보고에 "샌드박스 내부 실패 / 권한 상승 성공"을 함께 남긴다.

Step 5. 각 단계 결과를 기록
- 성공/실패만 적지 말고 실행 명령, 환경 제약, 대체 근거까지 남긴다.

Step 6. 실패 시
- 자동 수정 시도
- 수정 불가 시 원인 명확히 보고
- 실패 상태 숨기지 말 것

Step 7. evaluator 또는 사용자 보고 시 포함할 내용
- formatter / linter / test / build 결과
- 브라우저 자동화 결과
- 수동 검증 필요 여부
- 남은 리스크와 차단 이슈 여부

## Examples

사용자: "구현 끝났어, 검증해줘"
→ `docs/verification.md` 확인
→ formatter → linter → test → build 순서로 실행
→ 결과를 report-format.md 형식으로 보고

사용자: "실제로 실행해서 UI까지 평가해줘"
→ `docs/verification.md` 확인
→ 프런트 build 실행
→ `npm.cmd run test:e2e` 실행
→ Playwright 결과와 실패 스크린샷/리포트를 근거로 평가

## Troubleshooting

- 명령어 없음: `docs/verification.md`, `README`, `package.json`에서 스크립트 직접 확인
- 환경 없음: 실행 불가 항목 명시 후 나머지만 수행
- 테스트 실패: 자동 수정 1회 시도 → 실패 시 원인 보고
- Playwright 없음: 브라우저 자동화 도구 설치 필요 여부를 사용자에게 보고
- `npm` PowerShell 정책 오류: Windows에서는 `npm.cmd` 사용 우선
- `spawn EPERM`: 권한 상승 실행으로 환경 제약 여부 재확인
