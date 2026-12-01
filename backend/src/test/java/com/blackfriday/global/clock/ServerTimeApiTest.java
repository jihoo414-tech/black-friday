package com.blackfriday.global.clock;

import static org.assertj.core.api.Assertions.assertThat;

import com.blackfriday.ApiTest;
import com.blackfriday.global.web.ApiResponse;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;

class ServerTimeApiTest extends ApiTest {

	@Test
	void 서버_시각을_돌려준다() {
		ApiResponse<ServerTime> body = api.get().uri("/api/server-time")
				.exchange()
				.expectStatus().isOk()
				.expectBody(new ParameterizedTypeReference<ApiResponse<ServerTime>>() {
				})
				.returnResult().getResponseBody();

		assertThat(body.success()).isTrue();
		assertThat(Duration.between(body.data().now(), Instant.now()).abs()).isLessThan(Duration.ofSeconds(10));
	}

	record ServerTime(Instant now) {
	}
}
