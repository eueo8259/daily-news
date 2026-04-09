# Settings Research

## 1. 요청 요약
- 사용자 질문:
  `backend/ai-daily-news/ai-daily-news.db` 파일이 무엇인지 설명하고, 현재 설정 구조를 조사해 `settings/research.md`로 보고한다.
- 사용자 의도:
  현재 프로젝트가 어떤 DB 설정으로 동작하는지 확인하고, 사용자가 원하는 MySQL 방향과 얼마나 차이가 있는지 파악한다.

## 2. 현재 동작 요약
- 현재 백엔드는 SQLite 기준으로 설정되어 있다.
- 애플리케이션이 실행되거나 테스트 컨텍스트가 올라가면 `backend/ai-daily-news/ai-daily-news.db` 파일이 생성된다.
- 이 파일은 현재 애플리케이션의 로컬 SQLite 데이터베이스 파일이다.

## 3. ai-daily-news.db 파일의 정체
- 파일 경로:
  `C:\ai-daily-news\backend\ai-daily-news\ai-daily-news.db`
- 파일 의미:
  SQLite는 MySQL처럼 별도 서버 프로세스에 붙는 방식이 아니라, 로컬 파일 하나를 DB로 직접 사용한다.
- 생성 원인:
  `application.yml`의 datasource URL이 `jdbc:sqlite:./ai-daily-news.db` 로 설정되어 있어서, 백엔드 모듈 작업 디렉터리 기준으로 `.db` 파일이 생성된다.
- 확인 시점 정보:
  조사 시점에 파일 크기는 12,288 bytes였고, 마지막 수정 시각은 2026-04-09 오전 11:46:11이다.

## 4. 현재 설정 구조

### 4.1 빌드 의존성
- 파일:
  `C:\ai-daily-news\backend\ai-daily-news\build.gradle`
- 확인된 DB 관련 의존성:
  - `org.springframework.boot:spring-boot-starter-data-jpa`
  - `org.xerial:sqlite-jdbc`
  - `org.hibernate.orm:hibernate-community-dialects`
- 해석:
  현재 프로젝트는 JPA + SQLite 조합으로 동작하도록 명시되어 있다.
  MySQL 드라이버는 없다.

### 4.2 런타임 설정
- 파일:
  `C:\ai-daily-news\backend\ai-daily-news\src\main\resources\application.yml`
- 확인된 핵심 설정:
  - `spring.datasource.url: jdbc:sqlite:./ai-daily-news.db`
  - `spring.datasource.driver-class-name: org.sqlite.JDBC`
  - `spring.jpa.hibernate.ddl-auto: update`
  - `spring.jpa.properties.hibernate.dialect: org.hibernate.community.dialect.SQLiteDialect`
- 해석:
  datasource, JDBC driver, Hibernate dialect가 모두 SQLite에 맞춰져 있다.

### 4.3 설정 파일 구성 방식
- 현재 백엔드 리소스 설정 파일은 `application.yml` 단일 파일만 존재한다.
- `application-local.yml`, `application-dev.yml`, `application-prod.yml` 같은 프로파일 분리 설정은 없다.
- 즉 지금 구조는 "하나의 단일 설정 파일에 모든 환경 설정을 직접 적는 형태"다.

## 5. MySQL 기준에서 본 현재 상태
- 사용자가 원하는 방향:
  기존 RDB로 MySQL 사용
- 현재 상태:
  MySQL이 아니라 SQLite를 직접 사용 중
- 차이점:
  - DB 서버 없음
  - 접속 정보(host, port, db name, username, password) 없음
  - MySQL JDBC 드라이버 없음
  - Hibernate dialect가 SQLite 전용

## 6. MySQL로 전환하려면 바뀌는 지점
- `build.gradle`
  - SQLite JDBC 제거
  - MySQL JDBC 의존성 추가
  - SQLite 전용 dialect 의존성 제거 여부 검토
- `application.yml`
  - datasource URL을 MySQL URL로 변경
  - driver class를 MySQL용으로 변경
  - username/password 추가
  - Hibernate dialect를 MySQL 계열로 변경
- 로컬 실행 방식
  - 이제는 `.db` 파일이 아니라 실제 MySQL 서버가 필요
  - 로컬 MySQL, Docker MySQL, 또는 외부 MySQL 중 하나를 정해야 함

## 7. 영향 범위
- 영향 받는 영역:
  - 백엔드 빌드 의존성
  - 실행 환경 설정
  - 로컬 개발 실행 방식
  - 테스트 시 DB 연결 방식
- 코드 영향:
  현재 JPA 엔티티와 저장소 구조 자체는 MySQL로도 크게 유지 가능하다.
  즉 영향은 주로 설정과 인프라 쪽에 집중된다.

## 8. 결론
- `ai-daily-news.db`는 오류 파일이 아니라, 현재 설정이 SQLite이기 때문에 생성된 실제 로컬 DB 파일이다.
- 지금 프로젝트의 DB 설정은 MySQL이 아니라 SQLite 단일 파일 DB 구조로 되어 있다.
- 사용자가 MySQL을 원하면, 현재 상태는 요구사항과 맞지 않는다.
- 다만 애플리케이션 구조는 JPA 기반이라, 설정과 의존성을 바꾸는 방식으로 MySQL 전환은 비교적 단순하게 진행 가능하다.
