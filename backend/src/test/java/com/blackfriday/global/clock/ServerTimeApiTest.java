package com.blackfriday.global.clock;

import static org.assertj.core.api.Assertions.assertThat;

import com.blackfriday.ApiTest;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ServerTimeApiTest extends ApiTest {

	@Test
	void 서버_시각을_돌려준다() {
		var now = api.get().uri("/api/server-time")
				.exchange()
				.expectStatus().isOk()
				.expectBody(ServerTime.class)
				.returnResult().getResponseBody()
				.now();

		assertThat(Duration.between(now, Instant.now()).abs()).isLessThan(Duration.ofSeconds(10));
	}

	record ServerTime(Instant now) {
	}
}
