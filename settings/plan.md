# Settings Plan

## 1. 목표
- 사용자가 제시한 하네스 프레임워크의 큰 축을 기준으로 현재 저장소의 AI 문서 구조를 다시 설계한다.
- 이번 계획은 "새 기능 추가"가 아니라 "기존 문서 구조 리팩터링"을 목표로 한다.

## 2. 작업 범위
- 포함:
  - `docs/harness/*` 구조 재설계
  - 기존 `docs/planner/*`, `docs/generator/*`, `docs/evaluator/*`, `docs/verification.md`, `docs/harness-evolution.md`를 상위 프레임워크 축으로 재배치하는 문서 작업
- 제외:
  - 루트 `AGENTS.md` 수정
  - 백엔드/프론트엔드 코드 수정
  - `.claude`, `execute.py`, `phases/`, hooks 실제 구현

## 3. 리팩터링 기준
- 기존 의미를 바꾸지 않는다.
- 기존 문서의 역할과 관계를 더 쉽게 읽히도록 재배치한다.
- 현재 저장소에 없는 구조는 현재 운영 구조처럼 쓰지 않는다.
- 문서 수가 늘어나는 것보다 구조가 선명해지는 것을 우선한다.

## 4. 기준 프레임워크를 우리 저장소에 대응시키는 축
- Constitution
  - 대응: `AGENTS.md`
- Docs
  - 대응: `docs/planner/*`, `docs/generator/*`, `docs/evaluator/*`, `docs/verification.md`
- Commands and Verification
  - 대응: 역할별 `AGENTS.md`, `docs/harness-evolution.md`, `docs/verification.md`
- Scripts
  - 대응: `scripts/*`
- Phases
  - 대응: `docs/planner/plan.md`, `docs/generator/plan.md`, `docs/generator/execution.md`, `docs/evaluator/*`

## 5. 목표 문서 트리
- `docs/harness/architecture.md`
- `docs/harness/workflow.md`
- `docs/harness/adoption.md`

## 6. 스프린트 구성

### Sprint 1. 레이어 구조 문서
- 목표:
  기준 프레임워크의 각 축과 현재 저장소의 대응 관계를 한 문서에 정리한다.
- 대상:
  - `docs/harness/architecture.md`
- 반드시 담을 내용:
  - Constitution / Docs / Commands and Verification / Scripts / Phases 축
  - 각 축에 현재 저장소의 어떤 문서와 폴더가 대응되는지
  - 현재 구조가 역할 중심 문서 구조라는 점
- 완료 기준:
  - 처음 보는 사람도 이 저장소의 AI 문서 구조를 "레이어" 기준으로 읽을 수 있다.

### Sprint 2. 작업 흐름 문서
- 목표:
  plan -> execution -> evaluation -> verification 흐름을 정리한다.
- 대상:
  - `docs/harness/workflow.md`
- 반드시 담을 내용:
  - planner 문서가 무엇을 결정하는지
  - generator 문서가 무엇을 실행하는지
  - evaluator 문서가 무엇을 검증하는지
  - verification 문서와 scripts가 어디서 연결되는지
- 완료 기준:
  - 역할별 문서가 실제 작업 순서와 어떻게 연결되는지 설명할 수 있다.

### Sprint 3. 도입 상태 문서
- 목표:
  기준 프레임워크 대비 현재 있는 것과 없는 것, 나중에 넣을 수 있는 후보를 정리한다.
- 대상:
  - `docs/harness/adoption.md`
- 반드시 담을 내용:
  - 현재 이미 있는 요소
  - 아직 없는 요소
  - 나중에 도입할 수 있는 후보
  - 도입 시 주의점
- 완료 기준:
  - 현재 저장소가 기준 프레임워크와 얼마나 닮아 있고, 어디가 다른지 명확히 드러난다.

## 7. 실행 순서
1. Sprint 1에서 레이어 구조를 먼저 고정한다.
2. Sprint 2에서 그 구조를 실제 작업 흐름과 연결한다.
3. Sprint 3에서 현재/미도입/후보 상태를 정리한다.
4. 최종적으로 용어와 참조 관계를 정리한다.

## 8. 검증 기준
- `docs/harness/architecture.md`가 상위 진입점 역할을 해야 한다.
- `workflow.md`는 실제 현재 문서 흐름과 충돌하면 안 된다.
- `adoption.md`는 현재 없는 구조를 현재 기능처럼 서술하면 안 된다.
- 전체 결과가 "새 프레임워크 추가"가 아니라 "현재 구조를 다시 읽기 쉽게 만든 것"으로 보여야 한다.

## 9. 리스크
- 기준 프레임워크 축을 너무 강하게 맞추면 현재 저장소의 역할 중심 구조가 훼손될 수 있다.
- `architecture.md` 하나에 너무 많은 설명을 넣으면 다시 비대해질 수 있다.
- `workflow.md`와 `adoption.md`의 책임이 겹치지 않게 경계를 분명히 해야 한다.

## 10. 작업 메모
- 기존 `docs/harness/overview.md`는 메인 구조에서 제외하는 방향으로 본다.
- 다음 실제 수정은 Sprint 1인 `docs/harness/architecture.md`부터 시작한다.
