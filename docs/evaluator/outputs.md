# Evaluator Outputs

## evaluation-research.md 작성 규칙
- 비교 근거, 누락/충돌, 검증 결과, 코드 품질 근거를 기록한다.
- 각 근거는 기본적으로 짧은 bullet 요약으로 적는다.
- 디자인/품질 항목은 세부 처방보다 문제 성격과 방향을 중심으로 적는다.
- 필수 섹션:
  - Inputs Reviewed
  - Requirement Alignment
  - Planner vs Generator Gaps
  - Verification Evidence
  - Code Quality Evidence
  - Open Issues

## evaluation-report.md 작성 규칙
- 항목별 평가, JSON 점수, verdict, issue type을 기록한다.
- 점수 근거는 1~2문장으로 짧게 적는다.
- 구현자가 한 줄 지적만 맞추지 않도록 비차단 이슈는 지나치게 세세하게 쓰지 않는다.
- 사용자에게는 문서 갱신 사실과 핵심 verdict만 짧게 전달하고, 상세 평가는 이 문서에 남긴다.
- 필수 섹션:
  - Summary
  - Planner Evaluation
  - Generator Evaluation
  - Code Quality Scores
  - Verdict
  - Issue Type
  - Blocking Issues / Non-blocking Issues

## feedback.md 작성 규칙
- 재작업 대상, 수정 지시, 우선순위, 재평가 조건을 기록한다.
- required fixes는 blocking issue를 중심으로 구체적으로 쓴다.
- recommended fixes는 개선 목표 중심으로 짧게 쓴다.
- 채팅에서만 피드백을 전달하지 말고, 재작업에 필요한 내용은 반드시 이 문서에 반영한다.
- 필수 섹션:
  - Rework Target
  - Required Fixes
  - Recommended Fixes
  - Re-evaluation Conditions
