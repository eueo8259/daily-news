# Plan

## 목표
- 오늘 바로 한 번 실행 가능한 AI 기사 선별 및 Discord 전송 MVP를 구현한다.

## 변경 사항
- Spring Boot 백엔드에 RSS 수집, SQLite 저장, 필터링, Discord 전송, 수동 실행, 스케줄 실행 코드를 추가한다.
- H2 의존성을 SQLite로 교체하고, 애플리케이션 설정을 MVP 실행 중심으로 정리한다.

## 작업 단계
1. [완료] 현재 구조와 동작을 분석하고 변경 영향 범위를 문서화한다.
2. [완료] MVP 패키지 구조와 설정값 구조를 정의한다.
3. [완료] Article 엔티티와 JPA 저장소를 추가하고 SQLite 설정을 연결한다.
4. [완료] RSS 수집기와 중복 저장 로직을 구현한다.
5. [완료] 1차/2차 키워드 필터와 3차 LLM mock 필터를 구현한다.
6. [완료] 최대 3개 선정 로직과 Discord Webhook 전송 기능을 구현한다.
7. [완료] 스케줄러와 수동 실행 엔드포인트를 연결한다.
8. [완료] formatter, linter, test, build를 수행하고 결과를 반영한다.

## 검증 방법
- `./gradlew test` 또는 Windows 환경에 맞는 Gradle Wrapper 명령으로 테스트 실행
- `./gradlew build`로 컴파일 및 패키징 검증
- 필요 시 Spring Boot 기동 로그로 스케줄/수동 실행 빈 등록 확인
- 별도 formatter/linter 태스크는 현재 프로젝트에 설정되어 있지 않아 `test`, `check`, `build` 중심으로 검증했다.

## 리스크
- RSS 피드별 XML 구조 차이로 일부 항목 파싱 예외가 발생할 수 있다.
- Discord Webhook과 외부 RSS 호출은 네트워크/환경 변수 설정에 따라 실행 시점에 실패할 수 있다.
- LLM 필터는 현재 mock이므로 실제 품질보다 단순 동작에 초점을 둔다.
