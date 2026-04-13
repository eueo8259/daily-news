# Evaluator Criteria

## 평가 규칙
- 모든 평가는 근거 기반으로 수행한다.
- 모든 점수는 5점 만점으로 기록한다.
- 소수점은 한 자리까지만 허용한다.
- 점수는 문서, 코드, 테스트, 빌드 근거와 함께 기록한다.
- 근거 설명은 짧고 방향성 있게 기록한다.
- 디자인/품질 근거는 구현자가 여러 시도를 할 수 있도록 과도하게 세부 처방하지 않는다.
- 실행 실패, 테스트 실패, 런타임 오류 같은 blocking issue만 예외적으로 구체적으로 기록한다.
- 평가 기준은 전보다 나아졌다가 아닌 무조건 현재의 지금 결과물의 퀄리티를 바탕으로 이루어져야 한다.

## 기본 점수 형식
```json
{
  "design_quality": 0.0,
  "originality": 0.0,
  "completeness": 0.0,
  "functionality": 0.0,
  "readability": 0.0,
  "maintainability": 0.0,
  "reliability": 0.0,
  "testability": 0.0,
  "total_score": 0.0
}
```

## 웹 디자인 평가 기준

### Design Quality
- Definition:
  화면 구성, 시각 계층, 레이아웃 일관성, 상호작용 흐름의 품질
- Evaluation Points:
  정보 구조, 시각적 균형, 타이포그래피, 색상 사용, 인터랙션 흐름
- Scoring Guide:
  5.0은 구조와 시각 표현이 명확하고 완성도가 높다. 3.0은 기본 동작은 가능하지만 구조와 표현에 반복적인 마찰이 있다. 1.0은 핵심 화면 이해가 어렵다.

### Originality
- Definition:
  관습적 조합을 넘는 고유한 시각 방향과 아이디어의 수준
- Evaluation Points:
  차별화된 레이아웃, 비주얼 방향성, 표현의 일관성, 모방 여부
- Scoring Guide:
  5.0은 고유한 방향성이 명확하다. 3.0은 무난하지만 개성이 약하다. 1.0은 상투적이거나 다른 결과물과 구분이 어렵다.

### Completeness
- Definition:
  요구된 화면 요소와 상태가 빠짐없이 구현된 수준
- Evaluation Points:
  필수 화면 요소, 상태 처리, 반응형 고려, 누락 여부
- Scoring Guide:
  5.0은 요구 요소와 상태가 빠짐없이 반영된다. 3.0은 주요 흐름은 충족하지만 일부 상태 또는 요소가 빠진다. 1.0은 핵심 요구가 누락된다.

### Functionality
- Definition:
  디자인이 실제 사용 흐름과 상호작용을 지원하는 수준
- Evaluation Points:
  클릭 흐름, 피드백 제공, 접근 가능성, 사용성, 동작 적합성
- Scoring Guide:
  5.0은 사용자 흐름을 안정적으로 지원한다. 3.0은 기본 사용은 가능하지만 마찰이 있다. 1.0은 기능적 사용성이 낮다.

## 코드 품질 평가 기준

### Readability
- Definition:
  코드와 문서가 구조, 이름, 흐름 측면에서 빠르게 이해 가능한 상태
- Evaluation Points:
  책임 구분, 이름 품질, 흐름 명확성, 문서와 코드 정합성
- Scoring Guide:
  5.0은 추가 설명 없이 이해 가능하다. 3.0은 이해는 가능하지만 마찰이 있다. 1.0은 흐름 추적이 어렵다.

### Maintainability
- Definition:
  요구사항 변경과 버그 수정이 낮은 비용으로 가능한 상태
- Evaluation Points:
  책임 분리, 중복 제거, 변경 영향 추적 가능성, 설정 분리 수준
- Scoring Guide:
  5.0은 변경 지점이 명확하다. 3.0은 유지 가능하지만 누적 비용이 보인다. 1.0은 작은 수정도 광범위한 재작업을 유발한다.

### Reliability
- Definition:
  결과물이 검증 가능하고 누락이나 모순 없이 일관되게 동작하는 상태
- Evaluation Points:
  필수 입력 존재 여부, 예외 규칙, 검증 결과, 실행 기록, 누락 여부
- Scoring Guide:
  5.0은 재현 가능한 근거가 충분하다. 3.0은 동작은 가능하지만 공백이 있다. 1.0은 신뢰하기 어렵다.

### Testability
- Definition:
  결과물이 동일 기준으로 반복 검증 가능한 상태
- Evaluation Points:
  검증 절차, 테스트 결과, 빌드 결과, 템플릿 재사용성, 재평가 가능성
- Scoring Guide:
  5.0은 반복 평가가 쉽다. 3.0은 수동 해석이 일부 필요하다. 1.0은 검증 절차가 약하다.
