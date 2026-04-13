# Evaluator Workflow

## Step 1. evaluation-research.md 작성
- planner 입력 문서를 확인한다.
- generator 입력 문서를 확인한다.
- 실제 코드 변경 결과를 확인한다.
- 테스트 결과와 빌드 결과를 확인한다.
- 문서 간 누락, 충돌, 계획 대비 구현 차이, 검증 근거를 정리한다.
- 각 항목의 근거는 장문 설명 대신 짧은 요약으로 남긴다.

## Step 2. evaluation-report.md 작성
- Step 1에서 수집한 근거를 기준으로 planner와 generator를 평가한다.
- `docs/evaluator/criteria.md` 기준으로 점수를 산정한다.
- `docs/evaluator/verdict.md` 규칙에 따라 verdict와 issue type을 결정한다.
- blocking issue와 non-blocking issue를 분리한다.
- 점수 근거는 1~2문장 수준의 방향성 설명을 우선한다.

## Step 3. feedback.md 작성
- verdict와 issue type을 기준으로 재작업 대상을 지정한다.
- 수정 지시는 실행 가능한 문장으로 작성한다.
- blocking issue를 우선순위 최상단에 배치한다.
- 평가 불가 상태가 있어도 부족한 입력과 필요한 보완 항목을 포함한다.
- 디자인/품질 피드백은 해결책을 고정하지 말고 개선 목표 중심으로 쓴다.
