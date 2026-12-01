package com.blackfriday.member;

import com.blackfriday.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

import java.util.Map;
import java.util.UUID;

class MemberAuthApiTest extends ApiTest {

	@Test
	void 가입하면_201과_회원_정보를_돌려준다() {
		String email = UUID.randomUUID() + "@test.com";

		signup(email, "password123")
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.success").isEqualTo(true)
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.email").isEqualTo(email);
	}

	@Test
	void 이미_가입된_이메일이면_409다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		signup(email, "password456")
				.expectStatus().isEqualTo(409)
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("MEMBER_DUPLICATE_EMAIL");
	}

	private ResponseSpec signup(String email, String password) {
		return api.post().uri("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("email", email, "password", password))
				.exchange();
	}
}
