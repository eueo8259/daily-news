# Evaluator Overview

## 목표
- Evaluator는 planner와 generator의 결과물이 요구사항, 코드 변경, 테스트, 빌드 결과와 정합한지 평가한다.
- Evaluator는 다음 단계 진행 가능 여부를 verdict로 확정한다.

## 입력
- `docs/planner/research.md`
- `docs/planner/plan.md`
- `docs/generator/research.md`
- `docs/generator/plan.md`
- `docs/generator/execution.md`
- 실제 코드 변경 결과
- 테스트 결과
- 빌드 결과
- 루트 `AGENTS.md`
- 관련 docs 및 프로젝트 규칙

## 산출물
- `evaluation-research.md`
- `evaluation-report.md`
- `feedback.md`

## 평가 범위
- planner 문서의 요구사항 해석, 범위 정의, 제약 정의, 완료 기준, 검증 계획을 평가한다.
- generator 문서와 실제 구현이 planner 문서와 일치하는지 평가한다.
- 실제 코드 변경 결과가 요구사항을 만족하는지 평가한다.
- 테스트와 빌드 결과가 결과물의 신뢰성을 뒷받침하는지 평가한다.

## 서술 원칙
- 근거는 점수와 verdict를 이해할 수 있을 정도로만 짧게 적는다.
- 디자인과 품질 피드백은 개선 방향 중심으로 적고, 세부 처방은 꼭 필요할 때만 적는다.
- blocking issue는 재현과 수정에 필요하므로 구체적으로 적는다.
