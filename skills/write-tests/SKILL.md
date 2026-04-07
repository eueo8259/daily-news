---
name: write-tests
description: >
  새로 구현한 코드에 대한 테스트를 작성합니다.
  "테스트 짜줘", "테스트 코드 작성해줘",
  새 함수/모듈/API 구현 완료 후 요청 시 사용
---

# Write Tests

## Instructions

Step 1. 대상 코드 분석
- 함수/모듈의 입력과 출력 파악
- 예외 케이스 목록 작성

Step 2. 테스트 케이스 설계
- Happy path (정상 동작)
- Edge case (경계값)
- Error case (예외/실패)

Step 3. 프로젝트 기존 테스트 파일 참고
- 테스트 프레임워크 확인 (jest, pytest 등)
- 기존 테스트 스타일 그대로 따르기

Step 4. 테스트 작성 후 실행해서 통과 확인

Step 5. plan.md에 테스트 작성 완료 표시

## Examples

사용자: "NotificationService 테스트 짜줘"
→ NotificationService.ts 분석
→ send() 정상 발송 / 중복 방지 / 실패 시 에러 케이스 설계
→ 기존 테스트 스타일 참고해서 작성
→ 실행 후 통과 확인

## Troubleshooting

- 테스트 프레임워크 불명확: package.json 또는 README에서 확인
- 의존성 모킹 필요: 기존 mock 패턴 참고
- 테스트 실패: 코드 버그인지 테스트 버그인지 먼저 구분