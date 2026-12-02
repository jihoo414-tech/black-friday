package com.blackfriday.global.web;

import com.blackfriday.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Spring MVC가 상태를 정하는 예외도 공통 응답 형식으로 나간다. 시각 설정 API(test 프로필)를 빌려 쓴다. */
class GlobalExceptionHandlerApiTest extends ApiTest {

	@Test
	void 깨진_JSON을_보내면_400_INVALID_INPUT이다() {
		api.put().uri("/api/test/clock").contentType(MediaType.APPLICATION_JSON).body("{not json")
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.data").doesNotExist()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT");
	}

	@Test
	void 지원하지_않는_메서드로_부르면_405다() {
		api.get().uri("/api/test/clock")
				.exchange()
				.expectStatus().isEqualTo(405)
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("METHOD_NOT_ALLOWED");
	}
}
