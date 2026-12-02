package com.blackfriday.global.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

	GlobalExceptionHandler handler = new GlobalExceptionHandler();

	@Test
	void 규칙_위반은_에러_코드의_상태와_메시지로_응답한다() {
		ResponseEntity<ApiResponse<Void>> response = handler.handleBusiness(new BusinessException(TestErrorCode.SOLD_OUT));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(response.getBody().success()).isFalse();
		assertThat(response.getBody().error().code()).isEqualTo("TEST_SOLD_OUT");
		assertThat(response.getBody().error().message()).isEqualTo("품절입니다.");
	}

	@Test
	void 예상하지_못한_예외는_내부_메시지를_숨기고_500이다() {
		ResponseEntity<ApiResponse<Void>> response = handler.handleUnexpected(new IllegalStateException("db password=secret"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(response.getBody().error().code()).isEqualTo("INTERNAL_ERROR");
		assertThat(response.getBody().error().message()).doesNotContain("secret");
	}

	enum TestErrorCode implements ErrorCode {
		SOLD_OUT;

		@Override
		public HttpStatus status() {
			return HttpStatus.CONFLICT;
		}

		@Override
		public String code() {
			return "TEST_" + name();
		}

		@Override
		public String message() {
			return "품절입니다.";
		}
	}
}
