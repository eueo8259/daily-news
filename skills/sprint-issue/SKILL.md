---
name: sprint-issue
description: |
  [Trigger]: "이슈 만들어줘", "작업 쪼개줘", "GitHub 등록하고 브랜치 파줘" 등의 요청 시 발동.
  [Input]: 사용자 요구사항 또는 docs/research.md 문서.
  [Outcome]: 원자적 이슈 생성 + 이슈 연동 브랜치 생성 + 이슈 번호 반환.
version: 1.2
---

# Sprint Issue & Branch Skill

## 1. 목적 (Objective)
기획 단계의 요구사항을 GitHub Issue로 구체화함과 동시에, 해당 작업을 즉시 시작할 수 있도록 이슈 번호가 포함된 독립된 작업 브랜치를 생성한다.

## 2. 핵심 규칙 (Core Rules)
- **Atomic Issue:** 하나의 이슈는 하나의 작업(Feature/Fix/Refactor)만 담는다.
- **Traceable Branch:** 브랜치명은 반드시 `feature/#<이슈번호>-<kebab-case-명칭>` 형식을 따른다.
- **Base Branch Check:** 새로운 브랜치를 생성하기 전, 반드시 베이스 브랜치(`develop` 우선, 예외 시에만 `main`)로 이동한 상태인지 확인한다.
- **PR Base Rule:** 사용자가 별도로 지정하지 않으면 PR의 base branch는 반드시 `develop`으로 설정한다.

## 3. 워크플로우 (Instructions)

### Step 1. 입력 분석 및 유효성 검사
- `docs/research.md`를 기반으로 작업의 [대상, 목적, 완료 조건]을 파악한다.
- 정보가 부족할 경우 이슈 생성을 보류하고 사용자에게 질문한다.

### Step 2. 작업 분해 (Decomposition)
- 큰 단위의 작업은 `도메인/로직/API/테스트` 단위로 분해한다.
- 분해된 각 단위는 독립적인 이슈와 브랜치로 관리될 것임을 인지한다.

### Step 3. 이슈 생성 및 번호 추출
1. 아래 명령어로 이슈를 생성한다.
   `gh issue create --title "<type>: <description>" --body "<본문>"`
2. 생성 결과에서 **이슈 번호(#숫자)**를 추출하여 기록한다.

### Step 4. 브랜치 생성 및 작업 공간 셋업
1. **베이스 이동**: `git checkout develop` (프로젝트 표준 브랜치, 예외 시에만 `main`)
2. **브랜치 생성**: 이슈 번호를 조합하여 브랜치를 생성하고 이동한다.
   `git checkout -b feature/#<이슈번호>-<kebab-case-description>`
3. **상태 확인**: `git branch`를 통해 현재 브랜치가 정상적으로 생성/이동되었는지 확인한다.
4. **PR 생성 시 base 확인**: PR 생성 명령 또는 UI에서 base branch가 `develop`인지 확인한다.

## 4. 예시 (Examples)
- **User:** "로그인 기능 이슈 등록하고 브랜치 만들어줘."
- **Agent:**
    1. 이슈 생성: `feat: 카카오 소셜 로그인 구현` (#23)
    2. 브랜치 생성: `git checkout -b feature/#23-kakao-login`
    3. 보고: "이슈 #23 생성 및 feature/#23-kakao-login 브랜치 셋업을 완료했습니다. 코딩을 시작할까요?"

## 5. 트러블슈팅 (Troubleshooting)
- **Dirty Tree:** 커밋되지 않은 파일이 있어 브랜치 이동이 안 될 경우 `git stash`를 먼저 수행한다.
- **중복 브랜치:** 이미 동일 브랜치명이 존재할 경우 `git checkout <branch-name>`으로 이동만 수행한다.
- **번호 추출 실패:** CLI 출력을 다시 분석하거나 `gh issue list --limit 1`로 방금 만든 번호를 재확인한다.

## 6. 품질 및 테스트 기준 (Success Metrics)
1. **결과:** GitHub Issue와 로컬 브랜치가 모두 생성되었는가?
2. **과정:** 브랜치명에 이슈 번호(#)가 정확히 포함되었는가?
3. **형식:** 이슈 본문에 완료 조건(AC)이 명시되었는가?
4. **PR 기준:** 사용자가 별도로 요청하지 않은 한 PR base가 `develop`으로 설정되었는가?

## 7. 변경 이력 (Changelog)
- **v1.3**: 기본 베이스 브랜치와 PR base를 `develop` 우선으로 고정
- **v1.2**: 이슈 생성 후 즉시 연동 브랜치를 생성하는 로직 통합 (`feature/#num-desc` 규칙 적용)
- 
