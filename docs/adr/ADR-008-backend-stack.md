# ADR-008. 백엔드는 Java 21 + Spring Boot + Spring Modulith, DB는 MySQL 8로 만든다

| 항목 | 내용 |
|---|---|
| 상태 | 승인됨 |
| 날짜 | 2026-11-29 |
| 관련 | R-1, R-2, R-5, ADR-001, ADR-005, ADR-006 |

## 맥락
ADR-001은 모듈 의존 규칙을 자동으로 검사하라고 했고, ADR-006은 아웃박스와 전달기가 필요하다고 했다. ADR-005는 관계형 DB의 조건부 원자 갱신에 기대고 있다. 1인이 4~6주 안에 만들어야 하므로(R-1, R-2), 프레임워크가 해결해 주는 부분이 많을수록 핵심 도메인에 시간을 쓸 수 있다.

## 고려한 대안
**언어와 프레임워크**

| 기준 | A. Java 21 + Spring Boot | B. Kotlin + Spring Boot | C. TypeScript + NestJS |
|---|---|---|---|
| 모듈 경계 검사 | Spring Modulith | Spring Modulith | 직접 규칙을 세워야 함 |
| 아웃박스 | Spring Modulith 이벤트 발행 기록 | 같음 | 직접 구현 |
| 국내 백엔드 채용 시장 | 가장 넓음 | 늘고 있음 | 적음 |

**DB**

| 기준 | MySQL 8 | PostgreSQL 16 |
|---|---|---|
| 조건부 원자 갱신, 줄어든 행 수로 품절 판단 | 가능 | 가능 |
| 같은 행에 쓰기가 몰릴 때 | InnoDB 행 락 | 행 락 + 행 버전 정리 부담 |
| 아웃박스 폴링 (`SKIP LOCKED`) | 가능 | 가능 |
| 국내 커머스 실무 | 많이 씀 | 늘고 있음 |

두 DB 모두 요구를 충족하므로, DB는 기능보다 실무에서 얼마나 많이 쓰는지를 기준으로 골랐다.

## 결정
**Java 21 + Spring Boot + Spring Modulith**, DB는 **MySQL 8**을 택한다.
- ADR-001의 모듈 경계 검사와 ADR-006의 아웃박스를 Spring Modulith가 해결해 준다.
- 국내 커머스 실무와 가깝고, 핫 로우에서 InnoDB 락이 어떻게 동작하는지로 ADR-005의 측정 결과를 설명할 수 있다.

## 결과
- **장점**: 모듈 경계 검사, 이벤트 발행 기록을 직접 만들지 않는다.
- **단점**: Kotlin보다 코드가 길다. Spring Modulith 이벤트 발행 기록은 운영 중 재전달과 중복 무시를 해 주지 않는다(ADR-006).
- **후속 과제**:
  - `ApplicationModules.verify()` 테스트로 모듈 경계를 검사한다.
  - 운영 중 미완료 이벤트를 다시 전달하는 작업과, 받는 쪽의 처리한 이벤트 ID 기록을 만든다.
  - Spring Boot, Spring Modulith, MySQL의 정확한 버전은 프로젝트를 만들 때 고정한다.
