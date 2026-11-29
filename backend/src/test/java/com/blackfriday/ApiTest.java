package com.blackfriday;

import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/** 실제 앱을 MySQL, Redis 컨테이너와 함께 띄우고 HTTP로 호출하는 테스트의 기반. 컨텍스트와 컨테이너는 테스트끼리 공유된다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class ApiTest {

	//할당된 server port를 주입
	@LocalServerPort
	int port;

	//http 요청을 전송/응답 검증
	protected RestTestClient api;

	private boolean serverTimeChanged;

	@BeforeEach
	void setUpApiClient() {
		api = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
	}

	/** 서버 시각을 정한다. 컨텍스트를 공유하므로 테스트가 끝나면 실제 시각으로 되돌린다. */
	protected void setServerTime(Instant now) {
		serverTimeChanged = true;
		api.put().uri("/api/test/clock").body(Map.of("now", now.toString()))
				.exchange()
				.expectStatus().isNoContent();
	}

	@AfterEach
	void resetServerTime() {
		if (serverTimeChanged) {
			api.delete().uri("/api/test/clock").exchange().expectStatus().isNoContent();
		}
	}
}
