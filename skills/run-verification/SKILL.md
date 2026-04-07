---
name: run-verification
description: >
  구현 완료 후 검증을 실행합니다.
  "검증해줘", "테스트 돌려줘", "확인해줘",
  plan.md 구현 단계 완료 시 자동 수행
---

# Run Verification

## Instructions

Step 1. 프로젝트 루트의 README 또는 docs/verification.md에서 실행 명령 확인

Step 2. 아래 순서로 실행
1. formatter
2. linter
3. test
4. build / type-check

Step 3. 각 단계 결과를 기록

Step 4. 실패 시
- 자동 수정 시도
- 수정 불가 시 원인 명확히 보고
- 실패 상태 숨기지 말 것

Step 5. report-format.md 형식으로 검증 결과 보고

## Examples

사용자: "구현 끝났어, 검증해줘"
→ verification.md 확인
→ formatter → linter → test → build 순서로 실행
→ 결과를 report-format.md 형식으로 보고

## Troubleshooting

- 명령어 없음: README에서 스크립트 직접 확인
- 환경 없음: 실행 불가 항목 명시 후 나머지만 수행
- 테스트 실패: 자동 수정 1회 시도 → 실패 시 원인 보고