# Settings Research

## 1. 요청 요약
- 목적:
  사용자가 제시한 하네스 프레임워크 구조를 기준으로, 현재 저장소의 AI 관련 문서와 폴더를 유사한 레이어 구조로 다시 해석한다.
- 이번 단계의 목표:
  실제 문서 수정 전에, 현재 저장소의 어떤 요소가 각 레이어에 대응되는지 분석하고 구조 리팩터링 방향을 재정의한다.

## 2. 기준으로 삼을 프레임워크 구조
- 프로젝트 헌법:
  - `CLAUDE.md`
- 기획/설계 문서:
  - `docs/PRD.md`
  - `docs/ARCHITECTURE.md`
  - `docs/ADR.md`
  - `docs/UI_GUIDE.md`
- 실행 명령과 hooks:
  - `.claude/commands/*`
  - `.claude/settings.json`
- 실행 스크립트:
  - `scripts/execute.py`
  - `scripts/hooks/*`
- 실행 단위 관리:
  - `phases/*`

## 3. 현재 저장소에서 확인한 대응 요소

### 3.1 프로젝트 헌법 레이어
- 기준 구조:
  - `CLAUDE.md`
- 현재 저장소:
  - `AGENTS.md`
- 해석:
  현재 저장소의 최상위 공통 규칙 문서는 `AGENTS.md`다.

### 3.2 기획/설계 문서 레이어
- 기준 구조:
  - `docs/PRD.md`
  - `docs/ARCHITECTURE.md`
  - `docs/ADR.md`
  - `docs/UI_GUIDE.md`
- 현재 저장소:
  - `docs/planner/*`
  - `docs/generator/*`
  - `docs/evaluator/*`
  - `docs/verification.md`
- 해석:
  현재 저장소는 문서 종류별 분리보다 역할별 분리를 우선하는 구조다.
- 의미:
  기준 구조의 `PRD/ARCHITECTURE/ADR/UI_GUIDE`를 그대로 만들기보다, 현재 역할별 문서를 상위 카테고리로 재정렬하는 방식이 더 자연스럽다.

### 3.3 명령/검증 레이어
- 기준 구조:
  - `.claude/commands/harness.md`
  - `.claude/commands/review.md`
  - `.claude/settings.json`
- 현재 저장소:
  - 역할별 `AGENTS.md`
  - `docs/verification.md`
  - `docs/harness-evolution.md`
- 해석:
  현재 저장소에는 `.claude` 명령 구조는 없지만, 그 역할에 가까운 규칙 문서와 검증 기준은 이미 존재한다.

### 3.4 실행 스크립트 레이어
- 기준 구조:
  - `scripts/execute.py`
  - `scripts/hooks/*`
- 현재 저장소:
  - `scripts/*`
  - PowerShell 기반 실행/검증 스크립트
- 해석:
  현재 저장소는 phase 엔진이나 hook 체계보다는 실행 보조 스크립트 중심이다.

### 3.5 실행 단위 관리 레이어
- 기준 구조:
  - `phases/*`
- 현재 저장소:
  - `docs/planner/plan.md`
  - `docs/generator/plan.md`
  - `docs/generator/execution.md`
  - `docs/evaluator/*`
- 해석:
  현재 저장소는 파일 시스템 상의 `phases/` 폴더 대신, 계획 문서와 실행 문서로 단계를 관리한다.

## 4. 핵심 판단
- 이번 작업은 기준 프레임워크를 복제하는 작업이 아니다.
- 이번 작업은 현재 저장소를 기준 프레임워크의 레이어와 유사한 구조로 "설명 가능하게 재배치"하는 작업이다.
- 따라서 변경 대상은 기능이 아니라 문서 구조다.

## 5. 구조 리팩터링 관점에서의 문제점
- 현재는 planner / generator / evaluator로 역할 분리는 잘 되어 있지만, 이를 상위 프레임워크 관점에서 묶어 설명하는 폴더 구조가 약하다.
- 처음 보는 사람은 `AGENTS.md`, `planner`, `generator`, `evaluator`, `verification`, `scripts`가 서로 어떤 층위를 이루는지 이해하기 어렵다.
- 기준 프레임워크와 비교했을 때, 현재 저장소는 "레이어 이름"이 아니라 "역할 이름" 중심이라 입구 문서가 필요하다.

## 6. 리팩터링 방향

### 6.1 레이어를 먼저 세운다
- 앞으로의 설명 구조는 아래 다섯 축을 기준으로 잡는다.
  - Constitution
  - Docs
  - Commands and Verification
  - Scripts
  - Phases

### 6.2 기존 내용을 새 레이어에 매핑한다
- `AGENTS.md`는 Constitution 레이어로 둔다.
- `docs/planner/*`, `docs/generator/*`, `docs/evaluator/*`, `docs/verification.md`는 Docs 레이어로 재구성한다.
- `docs/harness-evolution.md`와 역할별 규칙 문서는 Commands and Verification 레이어 설명에 포함한다.
- `scripts/*`는 Scripts 레이어로 둔다.
- `plan.md`, `execution.md`, evaluator 문서는 Phases 레이어 설명에 포함한다.

### 6.3 새 내용을 발명하지 않는다
- `.claude`, `execute.py`, `phases/`가 현재 저장소에 없는 이상, 이를 새 운영 구조처럼 정의하지 않는다.
- 대신 "현재 저장소에서는 어떤 요소가 이 역할을 대신하는가"만 설명한다.

## 7. 문서 구조에 대한 재제안
- `docs/harness/architecture.md`
  - 기준 프레임워크 레이어와 현재 저장소 대응 관계를 설명하는 메인 문서
- `docs/harness/workflow.md`
  - 현재 저장소에서 plan -> execution -> evaluation이 어떻게 이어지는지 설명
- `docs/harness/adoption.md`
  - 기준 프레임워크 대비 현재 있는 것 / 없는 것 / 나중에 넣을 후보를 정리

## 8. 제외하는 방향
- `docs/harness/overview.md`는 필수 문서로 보지 않는다.
- 이유:
  별도 개요 문서를 두면 설명이 중복되고, 구조 리팩터링보다 소개 문서가 앞서는 문제가 생긴다.

## 9. 결론
- 이번 개편은 "하네스 소개문 작성"이 아니라 "현재 저장소를 하네스 레이어 기준으로 다시 배열하는 문서 리팩터링"이다.
- 따라서 다음 단계에서는 `overview`를 중심으로 가지 않고, `architecture -> workflow -> adoption` 순서로 문서를 재설계하는 것이 적절하다.
