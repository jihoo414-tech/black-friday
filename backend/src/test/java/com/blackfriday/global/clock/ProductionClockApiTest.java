package com.blackfriday.global.clock;

import com.blackfriday.ApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@ActiveProfiles(value = "prod", inheritProfiles = false)
@TestPropertySource(properties = { // 운영은 환경 변수로 받는다
		"JWT_SECRET=prod-test-secret-at-least-32-bytes-long!!",
		"OPERATOR_EMAIL=operator@prod.test",
		"OPERATOR_PASSWORD=operator-password" })
class ProductionClockApiTest extends ApiTest {

	@Test
	void 운영_환경에서는_시각_설정_API가_열리지_않는다() {
		api.put().uri("/api/test/clock").body(Map.of("now", "2026-11-27T00:00:00Z"))
				.exchange()
				.expectStatus().isNotFound();
		api.delete().uri("/api/test/clock")
				.exchange()
				.expectStatus().isNotFound();
	}
}
