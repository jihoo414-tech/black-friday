package com.blackfriday;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

/** 실제 앱을 MySQL, Redis 컨테이너와 함께 띄우고 HTTP로 호출하는 테스트의 기반. 컨텍스트와 컨테이너는 테스트끼리 공유된다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class ApiTest {

	@LocalServerPort
	int port;

	protected RestTestClient api;

	@BeforeEach
	void setUpApiClient() {
		api = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
	}
}
