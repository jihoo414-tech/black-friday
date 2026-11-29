package com.blackfriday;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ServerTimeApiTest extends ApiTest {

	@Test
	void 서버_시각을_돌려준다() {
		assertThat(Duration.between(serverTime(), Instant.now()).abs()).isLessThan(Duration.ofSeconds(10));
	}

	@Test
	void 테스트_환경에서는_서버_시각을_정할_수_있다() {
		var open = Instant.parse("2026-11-27T00:00:00Z");

		setServerTime(open);

		assertThat(serverTime()).isEqualTo(open);
	}

	@Test
	void 정한_시각은_되돌릴_수_있다() {
		setServerTime(Instant.parse("2020-01-01T00:00:00Z"));
		api.delete().uri("/api/test/clock").exchange().expectStatus().isNoContent();

		assertThat(Duration.between(serverTime(), Instant.now()).abs()).isLessThan(Duration.ofSeconds(10));
	}

	private Instant serverTime() {
		return api.get().uri("/api/server-time")
				.exchange()
				.expectStatus().isOk()
				.expectBody(ServerTime.class)
				.returnResult().getResponseBody()
				.now();
	}

	record ServerTime(Instant now) {
	}
}
