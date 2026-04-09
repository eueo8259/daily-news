# Evaluation Report Writing Guide

## 목적
이 문서는 실제 평가 결과와 최종 판정을 기록하는 문서이다.

이 문서의 역할은 다음과 같다.
- 항목별 pass/fail 판정
- blocking / non-blocking 이슈 구분
- 최종 verdict 결정
- 다음 액션 정의

이 문서는 근거 수집 문서가 아니다.

---

## 작성 원칙
- 모든 판정은 근거 기반으로 작성한다
- 평가 항목은 빠짐없이 기록한다
- 최종 verdict를 반드시 명시한다
- 문제 원인을 반드시 분류한다
- 모호한 표현을 쓰지 않는다

---

## 템플릿

# Evaluation Report

## 1. 최종 판정
- Verdict: pass | revise | reject
- Issue Type: planner_issue | generator_issue | shared_issue

## 2. planner 평가
### 2.1 요구사항 정합성
- pass / fail
- 근거:

### 2.2 범위 정의
- pass / fail
- 근거:

### 2.3 제약 조건
- pass / fail
- 근거:

### 2.4 완료 기준 / 검증 기준
- pass / fail
- 근거:

## 3. generator 평가
### 3.1 plan 준수 여부
- pass / fail
- 근거:

### 3.2 구현 범위 통제
- pass / fail
- 근거:

### 3.3 테스트 수행
- pass / fail
- 근거:

### 3.4 빌드 및 검증 결과
- pass / fail
- 근거:

### 3.5 execution 기록 품질
- pass / fail
- 근거:

## 4. 이슈 정리
### Blocking Issues
- 즉시 수정이 필요한 문제를 적는다.

### Non-Blocking Issues
- 진행은 가능하지만 보완이 필요한 문제를 적는다.

## 5. 다음 액션
- proceed
- return_to_planner
- return_to_generator
- re-evaluate_after_fix

## 6. 최종 요약
- 왜 이런 verdict가 나왔는지 3~5줄 이내로 정리한다.