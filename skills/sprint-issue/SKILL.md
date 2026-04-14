---
name: sprint-issue
description: |
  Trigger when the user asks to create an issue, split work into a tracked task,
  or create an issue-linked branch before implementation.
  Outcome: GitHub issue creation + issue-linked branch creation + issue number reporting.
version: 1.4
---

# Sprint Issue & Branch Skill

## 1. Objective
기획 문서나 요구사항을 GitHub Issue로 구체화하고, 그 이슈 번호가 포함된 작업 브랜치를 생성한다.

## 2. Core Rules
- **Atomic Issue:** 하나의 이슈는 하나의 작업 단위만 다룬다.
- **Base Branch:** 사용자가 별도로 지정하지 않으면 `develop`을 기준 브랜치로 사용한다.
- **PR Base Rule:** 사용자가 별도로 요청하지 않으면 PR base는 `develop`이다.
- **Traceable Branch:** 브랜치명에는 반드시 이슈 번호를 포함한다.

## 3. Branch Prefix Convention
작업 성격에 따라 브랜치 prefix를 선택한다.

- `feature/#<번호>-<kebab-case-description>`
  - 새 기능 구현
  - 사용자 흐름 추가
  - API/화면/기능 확장

- `refactor/#<번호>-<kebab-case-description>`
  - 리팩터링
  - 구조 개선
  - 계층 분리
  - 이름/패키지 재정리
  - 동작은 유지하고 내부 구조만 개선하는 작업

- `chore/#<번호>-<kebab-case-description>`
  - 문서 정리
  - 설정 정리
  - 빌드/도구/환경 정비
  - 테스트 산출물 정리
  - 유지보수성 개선이지만 기능/구조 리팩터링까지는 아닌 작업

## 4. Type Selection Rule
이슈 제목과 브랜치 prefix는 작업 성격을 함께 반영한다.

- 기능 구현이면:
  - issue title prefix: `feat:`
  - branch prefix: `feature/`

- 리팩터링이면:
  - issue title prefix: `refactor:`
  - branch prefix: `refactor/`

- 문서/설정/잡무 성격이면:
  - issue title prefix: `chore:` 또는 `docs:`
  - branch prefix: `chore/`

## 5. Workflow

### Step 1. Input Analysis
- `docs/research.md` 또는 사용자 요구사항을 기준으로 작업 목적과 완료 조건을 정리한다.
- 정보가 부족하면 이슈 생성 전에 보완이 필요한지 판단한다.

### Step 2. Issue Creation
아래 형식으로 이슈를 생성한다.

```bash
gh issue create --title "<type>: <description>" --body "<body>"
```

예:
- `feat: 좋아요한 아티클 목록 페이지 구현`
- `refactor: article board backend ddd restructuring`
- `chore: readme preview 갱신`

### Step 3. Issue Number Extraction
- 생성 결과에서 이슈 번호를 확인한다.
- 필요하면 `gh issue list --limit 1` 또는 반환 URL로 다시 확인한다.

### Step 4. Branch Creation
1. 기준 브랜치로 이동
   - 기본: `git checkout develop`
2. 작업 유형에 맞는 prefix 선택
3. 아래 형식으로 브랜치 생성 및 이동

```bash
git checkout -b <prefix>/#<issue-number>-<kebab-case-description>
```

예:
- `git checkout -b feature/#15-liked-articles-page`
- `git checkout -b refactor/#16-article-board-backend-ddd-refactor`
- `git checkout -b chore/#17-readme-preview-refresh`

### Step 5. Verification
- 현재 브랜치가 의도한 이름으로 생성되었는지 확인한다.
- 이후 구현/커밋/PR은 그 브랜치 기준으로 이어간다.

## 6. Troubleshooting
- **Dirty Tree:** 브랜치 이동이 막히면 먼저 `git stash`로 작업을 보관한다.
- **Existing Branch:** 동일한 브랜치명이 이미 있으면 새로 만들지 말고 해당 브랜치로 이동한다.
- **Wrong Prefix:** 작업 성격과 맞지 않는 브랜치를 만들었으면, 구현 전에 브랜치명을 바로 수정한다.

## 7. Success Metrics
- GitHub issue가 생성되었는가
- 브랜치명에 이슈 번호가 포함되었는가
- 브랜치 prefix가 작업 성격과 맞는가
- PR base가 기본적으로 `develop`으로 유지되는가

## 8. Changelog
- **v1.4**: 작업 성격에 따라 `feature / refactor / chore` 브랜치 규칙을 명시
- **v1.3**: 기본 base branch를 `develop` 우선으로 고정
- **v1.2**: 이슈 번호 포함 브랜치 규칙 도입
