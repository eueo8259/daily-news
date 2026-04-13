# Settings Plan

## 1. 목표
- 현재 SQLite 기반 DB 설정을 MySQL 기반 설정으로 전환한다.
- 로컬 SQLite 파일(`ai-daily-news.db`)이 더 이상 생성되지 않도록 만든다.
- 애플리케이션 코드 구조는 최대한 유지하고, 설정과 의존성 중심으로 변경한다.

## 2. 현재 동작 요약
- 현재 백엔드는 `application.yml`에서 `jdbc:sqlite:./ai-daily-news.db`를 사용한다.
- `build.gradle`에는 SQLite JDBC와 SQLite용 Hibernate dialect 의존성이 들어 있다.
- 실행 또는 테스트 시 `backend/ai-daily-news/ai-daily-news.db` 파일이 생성된다.

## 3. 변경 영향 범위
- 영향 받는 파일:
  - `C:\ai-daily-news\backend\ai-daily-news\build.gradle`
  - `C:\ai-daily-news\backend\ai-daily-news\src\main\resources\application.yml`
  - 필요 시 `C:\ai-daily-news\.gitignore`
  - 필요 시 테스트 설정 파일
- 영향 받는 영역:
  - DB 드라이버
  - datasource URL / 계정 정보
  - Hibernate dialect
  - 로컬 실행 방식
  - 테스트 DB 연결 방식

## 4. 변경 방향

### 4.1 의존성 변경
- `build.gradle`에서 SQLite 관련 의존성을 제거한다.
  - 제거 대상:
    - `org.xerial:sqlite-jdbc`
    - `org.hibernate.orm:hibernate-community-dialects`
- MySQL 드라이버를 추가한다.
  - 추가 대상 예시:
    - `runtimeOnly 'com.mysql:mysql-connector-j'`

### 4.2 datasource 설정 변경
- `application.yml`의 datasource를 MySQL 기준으로 바꾼다.
- 변경 방향:
  - `spring.datasource.url`:
    `jdbc:mysql://localhost:3306/ai_daily_news?useSSL=false&serverTimezone=Asia/Seoul&characterEncoding=UTF-8`
  - `spring.datasource.driver-class-name`:
    `com.mysql.cj.jdbc.Driver`
  - `spring.datasource.username` 추가
  - `spring.datasource.password` 추가
- 보안 관점:
  민감한 계정 정보는 장기적으로 `application-local.yml` 또는 환경변수로 분리하는 쪽이 바람직하다.

### 4.3 JPA 설정 변경
- `spring.jpa.properties.hibernate.dialect`를 MySQL용으로 변경한다.
  - 예시:
    `org.hibernate.dialect.MySQLDialect`
- `spring.jpa.hibernate.ddl-auto`는 우선 현재와 동일하게 `update` 유지 여부를 검토한다.
- 운영 관점에서는 추후 `validate` + migration 도구 도입이 더 바람직하지만, 지금은 MVP 단계이므로 우선순위는 낮다.

### 4.4 실행 환경 정리
- 로컬 파일 DB(`ai-daily-news.db`)에 의존하지 않도록 한다.
- MySQL 서버 준비 방식은 아래 중 하나로 확정해야 한다.
  1. 로컬 설치된 MySQL 사용
  2. Docker 기반 MySQL 사용
  3. 별도 개발용 MySQL 서버 사용
- 계획 단계에서는 현재 사용자의 기존 MySQL 환경에 맞춰 접속 정보만 연결하는 방향을 우선 가정한다.

### 4.5 테스트 전략
- 현재 테스트는 애플리케이션 컨텍스트를 올리므로 DB 연결 설정의 영향을 받는다.
- MySQL 전환 시 테스트가 외부 DB에 직접 의존하면 불안정해질 수 있다.
- 따라서 아래 중 하나를 선택해야 한다.
  1. 테스트 전용 `application-test.yml`을 두고 인메모리 DB/H2 사용
  2. Testcontainers MySQL 사용
  3. 로컬 MySQL 테스트 DB 사용
- MVP 기준 추천:
  테스트는 별도 테스트 설정으로 분리하고, 운영/로컬 실행만 MySQL을 사용한다.

## 5. 작업 단계
1. SQLite 사용 흔적과 MySQL 전환 범위를 다시 점검한다.
2. `build.gradle`의 DB 의존성을 SQLite에서 MySQL로 교체한다.
3. `application.yml`의 datasource/JPA 설정을 MySQL 기준으로 변경한다.
4. 필요하면 `application-local.yml` 또는 환경변수 기반 분리 전략을 추가한다.
5. 테스트가 외부 MySQL에 묶이지 않도록 테스트 설정 방식을 분리한다.
6. 로컬에 생성된 `ai-daily-news.db` 파일을 더 이상 사용하지 않도록 정리한다.
7. formatter, linter, test, build를 수행해 설정 변경의 영향이 없는지 확인한다.

## 6. 검증 방법
- 애플리케이션 실행 시 더 이상 `ai-daily-news.db` 파일이 생성되지 않는지 확인
- MySQL 연결 성공 로그 확인
- JPA 테이블 생성 또는 업데이트 동작 확인
- `gradlew test` 확인
- `gradlew build` 확인

## 7. 예상 리스크
- 로컬 MySQL 접속 정보가 준비되지 않으면 실행 실패 가능
- 테스트가 운영용 datasource를 그대로 타면 CI/로컬 환경에서 불안정해질 수 있음
- MySQL과 SQLite의 dialect 차이로 스키마 생성 결과가 일부 달라질 수 있음

## 8. 제안
- 구현 시에는 한 번에 크게 바꾸기보다 아래 순서가 가장 안전하다.
  1. 의존성 + datasource MySQL 전환
  2. 테스트 설정 분리
  3. 로컬 `.db` 파일 정리
- 추가로, 설정 담당 관점에서는 `application.yml` 하나에 계정 정보를 직접 넣기보다 `application-local.yml` 분리 또는 환경변수 주입 방식을 함께 도입하는 것을 권장한다.
