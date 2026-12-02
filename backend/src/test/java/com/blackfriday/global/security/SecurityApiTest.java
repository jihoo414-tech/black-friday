package com.blackfriday.global.security;

import com.blackfriday.ApiTest;
import org.junit.jupiter.api.Test;

class SecurityApiTest extends ApiTest {

	@Test
	void 비회원이_로그인이_필요한_API를_부르면_401이다() {
		api.get().uri("/api/orders")
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("UNAUTHORIZED");
	}

	@Test
	void 헬스체크는_로그인_없이_열린다() {
		api.get().uri("/actuator/health")
				.exchange()
				.expectStatus().isOk();
	}
}
