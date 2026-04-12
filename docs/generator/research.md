# Implementation Research

## 1. 현재 병목
- 지금 가장 큰 문제는 "어제 기사만 고르기"보다 "수집 입력 자체가 안정적이지 않다"는 점이다.
- 실제 실행에서 일부 피드는 정상 수집되지만, 일부 피드는 RSS URL이 깨졌거나 XML 형식이 불안정하다.
- 대표적으로 Google AI Blog, Anthropic News, OpenAI Research Index가 현재 RSS 수집 경로에서 실패한다.

## 2. 왜 막히는가
- 수집기는 한 피드라도 실패하면 전체는 계속 진행하지만, 깨진 피드가 계속 경고를 만들고 실제 수집 신뢰도를 떨어뜨린다.
- Anthropic과 OpenAI Research Index는 현재 설정된 RSS URL이 404를 반환한다.
- Google AI Blog는 현재 설정된 RSS 경로에서 XML 파싱 오류를 만든다.

## 3. 지금 단계에서 필요한 방향
- 날짜 필터링은 잠시 옆으로 두고, 먼저 "정상 RSS만 안정적으로 모은다"에 집중해야 한다.
- RSS로 안정적으로 가져올 수 없는 소스는 당장 RSS 수집 대상에서 빼기보다 HTML 확장 포인트로 분리하는 편이 안전하다.
- 즉 수집 계층을 아래처럼 나누는 것이 맞다.
  - RSS로 안정 수집 가능한 소스
  - HTML 수집기로 나중에 붙일 소스

## 4. 이번 수정 방향
- `application.yml`의 피드 정의를 실제 안정성 기준으로 재정렬한다.
- 현재 깨진 Google AI Blog, Anthropic News, OpenAI Research Index는 `HTML` 타입으로 내려서 RSS 수집기에서 제외한다.
- 수집기 테스트에는 malformed XML 피드가 섞여 있어도 다른 피드는 계속 수집된다는 케이스를 추가한다.

## 5. 기대 효과
- `POST /api/digest/run`이 깨진 특정 소스 때문에 흔들리지 않는다.
- 정상 RSS 소스만으로도 최소 수집 파이프라인은 안정적으로 유지된다.
- 이후 Google, Anthropic은 별도 HTML 수집기로 확장할 수 있다.
