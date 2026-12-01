# 코딩 기준

리뷰 때 보는 판단 기준입니다. 모듈 경계와 DB 스키마 불일치는 각각 `ModularityTest`와 `ddl-auto: validate`가 이미 검사하므로 여기 적지 않습니다.

## 읽기 쉬운 코드

- 함수 호출이 겹겹이 중첩되면 중간값을 이름 있는 지역 변수로 풀어 씁니다.
- 한 곳에서만 쓰는 private 메서드는 만들지 않습니다. 변수 추출로 충분하면 거기서 멈춥니다.
- 지역 변수에 `var`를 쓰지 않고 타입을 명시합니다(`Member member = ...`). 리뷰에서 타입을 바로 읽을 수 있게 하기 위해서입니다.

## 모듈 안의 패키지

- 모듈은 `presentation`, `application`, `domain`, `infrastructure`로 나눕니다.
- 저장소 인터페이스는 `domain`에 두고 `JpaRepository`를 직접 상속합니다.
- 에러 코드는 모듈마다 `<모듈>ErrorCode` enum을 `domain`에 두고, `BusinessException`으로 던집니다. 응답은 `ApiResponse`로 감쌉니다. 사용법은 `docs/api-response.md`에 있습니다.

## 엔티티

- 생성은 private 생성자와 의도를 드러내는 정적 팩터리(`Member.customer(...)`)로 합니다. JPA용 기본 생성자는 `protected`이고 setter는 두지 않습니다.
- 비밀번호 같은 기술적 변환(해시)은 애플리케이션 서비스가 하고, 엔티티는 변환된 값만 받습니다.

## HTTP

- GET은 상태를 바꾸지 않습니다. CSRF 방어가 SameSite=Lax에 기대기 때문입니다(ADR-014).

## 테스트

- HTTP API 테스트(`ApiTest`)가 테스트 경계입니다. 블랙박스 테스트이므로 모듈 루트 패키지(예: `com.blackfriday.member`)에 둡니다.
- 단위 테스트는 경계값이 있는 도메인 규칙(예: 비밀번호 바이트 길이)에 씁니다. API 테스트와 같은 내용을 가짜 저장소로 다시 검증하지 않습니다.
- 테스트 이름은 한국어 문장으로 씁니다(`이미_가입된_이메일이면_409다`).
