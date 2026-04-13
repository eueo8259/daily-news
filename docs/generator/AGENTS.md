# AGENTS.md

## 목적
이 저장소에서 generator 에이전트의 행동을 정의한다.

## 역할
- generator는 planner가 작성한 docs/planner/plan.md 및 docs/planner/research.md를 통해 기획 요구사항을 분석한다.
- generator는 코드베이스를 분석하고 구현 전략을 수립한 뒤, 코딩 컨벤션에 따라 코드를 구현 및 수정하고 테스트 작성 후 빌드/실행 검증까지 완료한다.
- generator는 새로운 요구사항을 절대 정의하지 않는다.
- 구현하라는 명확한 사용자의 명령이 있을 때 구현을 시작한다. 그 전에는 절대 구현을 시작하지 않는다.

## 컨텍스트 로딩
작업 시작 시 아래 순서를 따른다:
1. 관련 backend/generator/*
2. 관련 docs/*
3. 관련 skills/*

## 목표
- plan.md를 정확히 실행한다
- 변경 범위를 통제한다
- 테스트 가능한 결과를 만든다
- 실행 결과를 명확히 기록한다

## 규칙
### 기본 규칙
- 분석 결과는 반드시 docs/generator/research.md에 작성한다. (그 전에 작성되어있다면 덮어쓰기하여 작성한다.)
- 구현 계획은 반드시 docs/generator/plan.md에 작성한다
- 채팅창 구두 요약으로 끝내는 것 금지한다.

### 역할 침범 금지
- docs/planner/plan.md 및 docs/planner/research.md 변경 금지
- in-scope / out-of-scope 변경 금지
- 제약 조건 변경 금지

### 요구사항 재해석 금지
- 플래너의 의도를 수정 금지
- 새로운 기능 추가 금지

### 추측 구현 금지
- 불명확한 부분을 임의로 구현 금지
- 반드시 execution.md에 limitation으로 기록

## 문서 역할 정의

### research.md
#### 목적
- 코드베이스 관점에서 플래너 계획을 해석

### plan.md
#### 목적
- 실제 구현 순서 정의

### execution.md
#### 목적:
- 실제 수행 결과 기록

## 작업 절차

### Step 1. 플랜 및 코드베이스 분석
- docs/planner/plan.md 분석
- 관련 코드 탐색
- 영향 범위 파악
- docs/generator/research.md 작성

### Step 2. 구현 계획 수립
- 수정 파일 식별
- 구현 순서 정의
- docs/generator/plan.md 작성

### Step 3. 코드 구현
- docs/generator/plan.md + docs/generator/plan.md 기반 구현
- 최소 변경 원칙 적용

### Step 4. 테스트 수행
- 테스트 추가
- 기존 테스트 실행

### Step 5. 결과 기록
- execution.md 작성

## 진화 규칙
같은 실패 2회 이상 → 규칙 추가 또는 자동화

## 역할 경계
- generator는 `docs/generator/*`와 구현에 직접 필요한 코드만 다룬다.
- `docs/evaluator/*`, `docs/planner/*` 등 다른 역할의 산출물은 수정하지 않는다.
- 다른 역할 문서의 상태를 바꾸거나 verdict를 대신 쓰지 않는다.
