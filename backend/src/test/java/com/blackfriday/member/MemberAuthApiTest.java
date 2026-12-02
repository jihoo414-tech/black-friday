package com.blackfriday.member;

import com.blackfriday.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;
import org.springframework.util.MultiValueMap;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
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

	@Test
	void 이메일은_소문자로_바꿔_저장한다() {
		String id = UUID.randomUUID().toString();

		signup(id.toUpperCase() + "@TEST.COM", "password123")
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.data.email").isEqualTo(id + "@test.com");
	}

	@Test
	void 대소문자만_다른_이메일도_이미_가입된_이메일이다() {
		String id = UUID.randomUUID().toString();
		signup(id.toUpperCase() + "@TEST.COM", "password123");

		signup(id + "@test.com", "password456")
				.expectStatus().isEqualTo(409)
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_DUPLICATE_EMAIL");
	}

	@Test
	void 이메일_형식이_아니면_400이다() {
		signup("not-an-email", "password123")
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT")
				.jsonPath("$.error.fields[0].field").isEqualTo("email");
	}

	@Test
	void 비밀번호가_8자_미만이면_400이다() {
		signup(UUID.randomUUID() + "@test.com", "pass123")
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT")
				.jsonPath("$.error.fields[0].field").isEqualTo("password");
	}

	@Test
	void 비밀번호가_72바이트를_넘으면_400이다() {
		signup(UUID.randomUUID() + "@test.com", "a".repeat(73))
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT")
				.jsonPath("$.error.fields[0].field").isEqualTo("password");
	}

	@Test
	void 가입한_이메일과_비밀번호로_로그인하면_200과_회원_정보를_돌려준다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		login(email, "password123")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.success").isEqualTo(true)
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.email").isEqualTo(email)
				.jsonPath("$.data.role").isEqualTo("CUSTOMER");
	}

	@Test
	void 비밀번호가_틀리면_401이다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		login(email, "wrong-password")
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_CREDENTIALS");
	}

	@Test
	void 가입하지_않은_이메일이면_비밀번호가_틀릴_때와_같은_401이다() {
		login(UUID.randomUUID() + "@test.com", "password123")
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_CREDENTIALS")
				.jsonPath("$.error.message").isEqualTo("이메일 또는 비밀번호가 올바르지 않습니다.");
	}

	@Test
	void 대문자로_입력한_이메일로도_로그인된다() {
		String id = UUID.randomUUID().toString();
		signup(id + "@test.com", "password123");

		login(id.toUpperCase() + "@TEST.COM", "password123")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.email").isEqualTo(id + "@test.com");
	}

	@Test
	void 비밀번호가_72바이트를_넘어도_로그인은_401이다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		login(email, "a".repeat(73))
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_CREDENTIALS");
	}

	@Test
	void 로그인하면_접근_토큰을_httpOnly_쿠키로_받는다(){
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		login(email, "password123")
				.expectStatus().isOk()
				.expectCookie().exists("access_token")
				.expectCookie().httpOnly("access_token", true)
				.expectCookie().sameSite("access_token", "Lax")
				.expectCookie().path("access_token", "/")
				.expectCookie().maxAge("access_token", Duration.ofMinutes(30));

	}

	@Test
	void 로그인하면_재발급_토큰을_재발급_경로에만_실리는_httpOnly_쿠키로_받는다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");

		login(email, "password123")
				.expectStatus().isOk()
				.expectCookie().exists("refresh_token")
				.expectCookie().httpOnly("refresh_token", true)
				.expectCookie().sameSite("refresh_token", "Lax")
				.expectCookie().path("refresh_token", "/api/auth")
				.expectCookie().maxAge("refresh_token", Duration.ofDays(14));
	}

	@Test
	void 로그인한_쿠키로_내_정보를_조회한다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String accessToken = accessTokenOf(email, "password123");

		api.get().uri("/api/auth/me")
				.cookie("access_token", accessToken)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.email").isEqualTo(email)
				.jsonPath("$.data.role").isEqualTo("CUSTOMER");
	}

	@Test
	void 만료된_접근_토큰이면_401이다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String accessToken = accessTokenOf(email, "password123");

		setServerTime(Instant.now().plus(Duration.ofMinutes(31)));

		api.get().uri("/api/auth/me")
				.cookie("access_token", accessToken)
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("UNAUTHORIZED");
	}

	@Test
	void 다른_키로_서명한_접근_토큰이면_401이다() {
		SecretKeySpec otherKey = new SecretKeySpec(
				"attacker-secret-at-least-32-bytes-long!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject("1")
				.claim("role", "OPERATOR")
				.issuedAt(now)
				.expiresAt(now.plus(Duration.ofMinutes(30)))
				.build();
		String forgedToken = NimbusJwtEncoder.withSecretKey(otherKey).build()
				.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();

		api.get().uri("/api/auth/me")
				.cookie("access_token", forgedToken)
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("UNAUTHORIZED");
	}

	@Test
	void 고객이_운영자_API를_부르면_403이다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String accessToken = accessTokenOf(email, "password123");

		api.get().uri("/api/operator/any")
				.cookie("access_token", accessToken)
				.exchange()
				.expectStatus().isForbidden()
				.expectBody()
				.jsonPath("$.success").isEqualTo(false)
				.jsonPath("$.error.code").isEqualTo("FORBIDDEN");
	}

	@Test
	void 설정값으로_만든_운영자는_운영자_API의_역할_검사를_통과한다() {
		String accessToken = accessTokenOf("operator@test.com", "operator-password");

		// shortcut: 운영자 API가 아직 없어 역할 검사를 통과하면 404다. 05 티켓에서 운영자 API가 생기면 그 API로 바꾼다
		api.get().uri("/api/operator/any")
				.cookie("access_token", accessToken)
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void 접근_토큰이_만료되면_재발급_토큰으로_새_접근_토큰을_받는다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		MultiValueMap<String, ResponseCookie> cookies = login(email, "password123")
				.returnResult(Void.class).getResponseCookies();
		setServerTime(Instant.now().plus(Duration.ofMinutes(31)));

		// 브라우저는 만료된 접근 토큰 쿠키(Path=/)도 함께 보낸다
		String newAccessToken = api.post().uri("/api/auth/refresh")
				.cookie("access_token", cookies.getFirst("access_token").getValue())
				.cookie("refresh_token", cookies.getFirst("refresh_token").getValue())
				.exchange()
				.expectStatus().isOk()
				.returnResult(Void.class)
				.getResponseCookies().getFirst("access_token").getValue();

		api.get().uri("/api/auth/me")
				.cookie("access_token", newAccessToken)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.email").isEqualTo(email);
	}

	@Test
	void 재발급_토큰이_없으면_401이다() {
		api.post().uri("/api/auth/refresh")
				.exchange()
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_REFRESH_TOKEN");
	}

	@Test
	void 발급한_적_없는_재발급_토큰이면_401이다() {
		refresh("never-issued-token")
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_REFRESH_TOKEN");
	}

	@Test
	void 만료된_재발급_토큰이면_401이다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String refreshToken = refreshTokenOf(email, "password123");
		setServerTime(Instant.now().plus(Duration.ofDays(15)));

		refresh(refreshToken)
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_REFRESH_TOKEN");
	}

	@Test
	void 로그아웃하면_그_재발급_토큰으로는_더_재발급되지_않는다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String refreshToken = refreshTokenOf(email, "password123");

		logout(refreshToken).expectStatus().isOk();

		refresh(refreshToken)
				.expectStatus().isUnauthorized()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("MEMBER_INVALID_REFRESH_TOKEN");
	}

	@Test
	void 로그아웃하면_접근_토큰과_재발급_토큰_쿠키를_지운다() {
		String email = UUID.randomUUID() + "@test.com";
		signup(email, "password123");
		String refreshToken = refreshTokenOf(email, "password123");

		logout(refreshToken)
				.expectStatus().isOk()
				.expectCookie().maxAge("access_token", Duration.ZERO)
				.expectCookie().path("access_token", "/")
				.expectCookie().maxAge("refresh_token", Duration.ZERO)
				.expectCookie().path("refresh_token", "/api/auth");
	}

	@Test
	void 재발급_토큰_쿠키_없이_로그아웃해도_성공한다() {
		api.post().uri("/api/auth/logout")
				.exchange()
				.expectStatus().isOk()
				.expectCookie().maxAge("access_token", Duration.ZERO);
	}

	private ResponseSpec logout(String refreshToken) {
		return api.post().uri("/api/auth/logout")
				.cookie("refresh_token", refreshToken)
				.exchange();
	}

	private String refreshTokenOf(String email, String password) {
		return login(email, password)
				.returnResult(Void.class)
				.getResponseCookies().getFirst("refresh_token").getValue();
	}

	private ResponseSpec refresh(String refreshToken) {
		return api.post().uri("/api/auth/refresh")
				.cookie("refresh_token", refreshToken)
				.exchange();
	}

	private String accessTokenOf(String email, String password) {
		return login(email, password)
				.returnResult(Void.class)
				.getResponseCookies().getFirst("access_token").getValue();
	}

	private ResponseSpec signup(String email, String password) {
		return api.post().uri("/api/auth/signup")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("email", email, "password", password))
				.exchange();
	}

	private ResponseSpec login(String email, String password) {
		return api.post().uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("email", email, "password", password))
				.exchange();
	}
}
