# ADR-015. 모든 API 응답을 같은 껍데기로 감싸고, 성공 여부는 HTTP 상태 코드와 함께 보낸다

| 항목 | 내용 |
|---|---|
| 상태 | 승인됨 |
| 날짜 | 2026-11-29 |
| 관련 | ADR-001, ADR-011, ADR-012 |

## 맥락
프론트엔드는 AI에게 맡기므로(ADR-012) 응답을 읽는 방법이 하나여야 실수가 적다. 회원가입과 로그인부터 "이미 가입된 이메일", "잘못된 로그인 정보"처럼 화면이 구분해서 보여 줄 실패가 생긴다. 401/403은 Spring Security 필터에서 끝나 `@RestControllerAdvice`까지 오지 않는다.

## 고려한 대안
| 기준 | A. 감싸지 않음, 실패만 ProblemDetail(RFC 9457) | B. 성공·실패 모두 `{success, data, error}` |
|---|---|---|
| 프론트가 읽는 형식 | 성공과 실패가 다름 | 하나 |
| 컨트롤러 코드 | 그대로 | `ApiResponse.ok(...)` 한 줄 |
| 표준 | 따름 | 따르지 않음 |

감싸는 방법은 컨트롤러에서 직접 감싸기와 `ResponseBodyAdvice`로 자동 감싸기를 견줬다. 자동은 String 반환, actuator, 이미 감싼 에러 응답마다 예외 규칙이 늘어서 고르지 않았다.

## 결정
**B. 컨트롤러가 `ApiResponse.ok(data)`를 직접 반환하고, 실패는 `GlobalExceptionHandler`가 `ApiResponse.fail(...)`로 만든다.**
- HTTP 상태 코드는 정확하게 쓴다. 실패를 200으로 보내지 않는다.
- body가 없는 응답(204)과 `/actuator/health`는 감싸지 않는다.
- 에러 코드는 `ErrorCode`를 구현한 각 모듈의 enum이 가진다. 공통 모듈에는 모듈과 무관한 코드(`CommonErrorCode`)만 둔다.
- 규칙 위반은 `BusinessException(errorCode)`로 던진다.
- 예상하지 못한 예외는 500과 고정 메시지만 보내고, 내용은 로그에만 남긴다.
- Security 필터의 401/403은 `HandlerExceptionResolver`로 넘겨 같은 핸들러가 쓴다.

## 결과
- **장점**: 프론트는 `success`와 `error.code`만 보면 된다. 에러 코드가 모듈 안에 있어 `global`이 다른 모듈의 사정을 모른다.
- **단점**: 표준(RFC 9457)이 아니다. 컨트롤러마다 감싸는 한 줄이 들어간다.
