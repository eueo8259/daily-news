# Implementation Plan

## 1. 목표
- 최신 기사 보드 백엔드를 DDD 스타일로 재배치한다.
- 기능 변경 없이 구조만 정리한다.

## 2. 작업 범위
- presentation 계층 분리
  - controller 내부 DTO 외부 파일로 분리
- application 계층 정리
  - 서비스 내부 command/result record 제거
- domain 계층 도입
  - 기사 read model
  - 좋아요 read model
- infrastructure 계층 분리
  - 공식 기사 수집기
  - 좋아요 JPA 엔티티/저장소

## 3. 구현 단계
1. 컨트롤러를 `presentation.article`로 이동한다.
2. request/response DTO를 `presentation.article.dto`로 분리한다.
3. 기사/좋아요 서비스는 `application.article`로 이동한다.
4. 서비스 내부 record는 외부 타입으로 뺀다.
5. `OfficialArticle`, `LikedArticle` 도메인 타입을 만든다.
6. 수집기와 JPA 저장소를 `infrastructure` 패키지로 이동한다.
7. 테스트 패키지와 import를 새 구조에 맞게 정리한다.

## 4. 완료 조건
- `/api/articles` 동작 유지
- `/api/articles/liked` 동작 유지
- 최근 6개월 필터 유지
- 좋아요 저장/조회/삭제 유지
- `.\gradlew.bat test build` 통과

## 5. 구현 후 확인 사항
- presentation이 application 타입만 참조하는지
- application이 domain/infrastructure를 명확히 나누는지
- controller 내부 record가 사라졌는지
- service 내부 record가 사라졌는지
