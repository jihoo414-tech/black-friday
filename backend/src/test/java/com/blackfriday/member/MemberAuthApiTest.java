package com.blackfriday.member;

import com.blackfriday.ApiTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class MemberAuthApiTest extends ApiTest {

	@Test
	void 가입하면_201과_회원_정보를_돌려준다() {
		var email = UUID.randomUUID() + "@test.com";

		api.post().uri("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("email", email, "password", "password123"))
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.success").isEqualTo(true)
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.email").isEqualTo(email);
	}
}
