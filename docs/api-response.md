# API 응답과 예외 처리 사용법

모든 API는 같은 모양으로 응답합니다(ADR-015). 이 문서는 컨트롤러와 서비스에서 그 모양을 어떻게 만드는지 설명합니다. 코드는 `com.blackfriday.global.web`에 있습니다.

## 응답 모양

성공:

```json
{ "success": true, "data": { "id": 1, "email": "a@b.com" }, "error": null }
```

실패:

```json
{
  "success": false,
  "data": null,
  "error": { "code": "MEMBER_DUPLICATE_EMAIL", "message": "이미 가입된 이메일입니다.", "fields": null }
}
```

- HTTP 상태 코드는 실제 결과와 맞습니다. 실패를 200으로 보내지 않습니다.
- 프론트는 `error.code`로 분기하고, `error.message`는 화면에 그대로 보여 줘도 됩니다.
- `fields`는 입력 검증 실패에만 채워집니다.

## 성공 응답: 컨트롤러가 직접 감싼다

```java
@PostMapping("/signup")
@ResponseStatus(HttpStatus.CREATED)
ApiResponse<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
	var member = memberService.signup(request.email(), request.password());
	return ApiResponse.ok(SignupResponse.from(member));
}
```

- 반환 타입은 `ApiResponse<T>`입니다. 자동으로 감싸 주는 장치는 없습니다.
- 상태 코드는 `@ResponseStatus`로 정합니다. 기본은 200입니다.
- 응답 헤더를 써야 할 때(쿠키를 굽거나 지울 때)만 `ResponseEntity<ApiResponse<T>>`로 감싸 헤더를 붙입니다. 반환 타입만 보고 헤더를 건드리는 메서드를 알 수 있게 하기 위해서입니다.
- 보낼 body가 없으면(삭제 등) `@ResponseStatus(HttpStatus.NO_CONTENT)`에 `void`를 반환하고 감싸지 않습니다.

## 실패 응답: 예외를 던진다

규칙 위반은 그 모듈의 에러 코드로 `BusinessException`을 던집니다. 응답은 `GlobalExceptionHandler`가 만듭니다.

```java
if (memberRepository.existsByEmail(email)) {
	throw new BusinessException(MemberErrorCode.DUPLICATE_EMAIL);
}
```

- 컨트롤러에서 `try/catch`로 실패 응답을 만들지 않습니다.
- `BusinessException`의 하위 클래스는 만들지 않는 것이 기본입니다. 예외에 추가 데이터를 실어야 하거나, 특정 예외만 골라서 잡아야 할 때만 만듭니다.

## 새 에러 코드 추가하기

모듈마다 `<모듈>ErrorCode` enum을 그 모듈의 `domain` 패키지에 두고 `ErrorCode`를 구현합니다. `MemberErrorCode`를 복사해서 시작하면 됩니다.

```java
public enum OrderErrorCode implements ErrorCode {

	OUT_OF_STOCK(HttpStatus.CONFLICT, "품절된 상품이 있습니다."),
	ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다.");

	// status, message 필드와 생성자는 MemberErrorCode와 같다

	@Override
	public String code() {
		return "ORDER_" + name();
	}
}
```

| 항목 | 규칙 |
|---|---|
| 위치 | 그 모듈의 `domain`. `global.web`에는 모든 모듈이 쓰는 `CommonErrorCode`만 둡니다 |
| `code()` | `"<모듈>_" + name()`. 프론트가 분기에 쓰므로 한 번 정하면 바꾸지 않습니다 |
| `message()` | 사용자에게 그대로 보여도 되는 문장. 내부 사정(SQL, 클래스 이름, ID)을 담지 않습니다 |
| `status()` | 아래 표를 따릅니다 |

| 상황 | 상태 |
|---|---|
| 입력 형식이 틀림 | 400 |
| 로그인 안 됨, 로그인 정보가 틀림 | 401 |
| 로그인했지만 권한이 없음, 남의 자원 | 403 |
| 대상이 없음 | 404 |
| 현재 상태와 충돌(중복, 품절, 이미 결제됨) | 409 |

보안 때문에 일부러 뭉뚱그리는 코드도 있습니다. 로그인 실패는 이메일이 없든 비밀번호가 틀리든 `MEMBER_INVALID_CREDENTIALS` 하나입니다. 나누면 가입 여부가 드러납니다.

## 입력 검증: `@Valid`만 붙인다

Request record에 Bean Validation 애너테이션을 달고 컨트롤러 파라미터에 `@Valid`를 붙입니다.

```java
record SignupRequest(
		@NotBlank(message = "이메일을 입력해 주세요.") @Email(message = "이메일 형식이 아닙니다.") String email,
		@NotBlank(message = "비밀번호를 입력해 주세요.") String password) {
}
```

검증에 실패하면 400 `INVALID_INPUT`이 나가고, `fields`에 필드별 이유가 담깁니다. `reason`은 애너테이션의 `message`이므로 한국어로 적습니다.

```json
{ "code": "INVALID_INPUT", "message": "입력값을 확인해 주세요.",
  "fields": [{ "field": "email", "reason": "이메일 형식이 아닙니다." }] }
```

형식 검사(빈 값, 이메일 모양)는 Request에서 하고, 도메인 규칙(비밀번호 바이트 길이 등)은 도메인에서 검사해 `BusinessException`을 던집니다.

## 직접 던지지 않아도 처리되는 것

| 원인 | 상태 | `error.code` |
|---|---|---|
| `@Valid` 검증 실패 | 400 | `INVALID_INPUT` (`fields` 포함) |
| 깨진 JSON, 타입이 안 맞는 파라미터 | 400 | `INVALID_INPUT` |
| 로그인 없이 보호된 API 호출(Security 필터) | 401 | `UNAUTHORIZED` |
| 권한 없는 API 호출(Security 필터) | 403 | `FORBIDDEN` |
| 없는 경로 | 404 | `NOT_FOUND` |
| 지원하지 않는 HTTP 메서드 | 405 | `METHOD_NOT_ALLOWED` |
| 그 밖의 모든 예외 | 500 | `INTERNAL_ERROR` |

500은 메시지를 고정해서 보내고, 실제 예외는 서버 로그에만 남깁니다. 500이 보이면 처리하지 못한 경우라는 뜻이므로, 예상할 수 있는 실패라면 에러 코드를 만들어 `BusinessException`으로 바꿉니다.

## 하지 말 것

- 실패를 `ApiResponse.ok(...)`나 200으로 보내기.
- 컨트롤러에서 `ApiResponse.fail(...)`을 직접 만들어 반환하기. 실패는 예외로만 만듭니다.
- 다른 모듈의 에러 코드 enum을 가져다 쓰기. 필요하면 자기 모듈에 코드를 만듭니다.
- 예외 메시지에 내부 값(ID, 쿼리, 스택)을 넣어 사용자에게 보내기.
- `RuntimeException`, `IllegalArgumentException`을 규칙 위반에 쓰기. 500으로 나갑니다.

## 테스트에서 확인하기

API 테스트는 상태 코드와 `error.code`를 함께 확인합니다.

```java
api.post().uri("/api/auth/signup")
		.body(new SignupRequest("a@b.com", "password1!"))
		.exchange()
		.expectStatus().isEqualTo(409)
		.expectBody()
		.jsonPath("$.success").isEqualTo(false)
		.jsonPath("$.error.code").isEqualTo("MEMBER_DUPLICATE_EMAIL");
```

## 프론트엔드에서 읽기

```ts
type ApiResponse<T> = {
  success: boolean
  data: T
  error: { code: string; message: string; fields: { field: string; reason: string }[] | null } | null
}

const body = (await res.json()) as ApiResponse<SignupResponse>
if (!body.success) {
  // body.error.code로 분기하고, body.error.message를 보여 준다
}
```
