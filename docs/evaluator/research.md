# Evaluation Research Writing Guide

## 목적
이 문서는 planner와 generator의 산출물을 평가하기 전에
필요한 근거를 수집하고 비교하는 문서이다.

이 문서의 역할은 다음과 같다.
- planner 계획과 generator 실행 결과를 비교
- 요구사항 대비 누락/충돌 확인
- 테스트/빌드/검증 결과 정리
- 최종 판정에 필요한 근거 확보

이 문서는 최종 판정 문서가 아니다.

---

## 작성 원칙
- 사실과 근거 중심으로 작성한다
- planner 산출물과 generator 산출물을 분리해서 본다
- 코드/문서/테스트 결과를 연결해서 본다
- 아직 판정하지 않은 내용은 판정처럼 쓰지 않는다

---

## 템플릿

# Evaluation Research

## 1. 평가 대상 요약
- 어떤 작업을 평가하는지 한두 문장으로 요약한다.

## 2. planner 산출물 검토
- research.md 존재 여부
- plan.md 존재 여부
- 목표 / 범위 / 제약 / 완료 기준 / 검증 기준 요약
- 모호한 부분 또는 누락 의심 항목

## 3. generator 산출물 검토
- implementation-research.md 존재 여부
- implementation-plan.md 존재 여부
- execution.md 존재 여부
- 실제 구현 내용 요약
- 계획 대비 차이점

## 4. 요구사항 대비 비교
- 원래 목표와 실제 결과 비교
- 충족된 항목
- 미충족 항목
- 불확실한 항목

## 5. 테스트 및 검증 근거
- 테스트 수행 여부
- 빌드 결과
- 정적 검사 결과
- 수동 검증 결과
- verification 항목 충족 여부

## 6. 이슈 후보
- planner_issue 후보
- generator_issue 후보
- shared_issue 후보

## 7. 평가 메모
- 최종 report에 반영해야 할 핵심 포인트 정리