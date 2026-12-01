package com.blackfriday.global.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** 접근 토큰(JWT, 30분)을 만들어 httpOnly 쿠키로 돌려준다 (ADR-011, ADR-014). */
@Component
public class AccessTokenIssuer {

	public static final String COOKIE_NAME = "access_token";
	private static final Duration TTL = Duration.ofMinutes(30);

	private final JwtEncoder jwtEncoder;
	private final Clock clock;
	private final boolean secureCookie;

	AccessTokenIssuer(JwtEncoder jwtEncoder, Clock clock,
			@Value("${blackfriday.cookie.secure}") boolean secureCookie) {
		this.jwtEncoder = jwtEncoder;
		this.clock = clock;
		this.secureCookie = secureCookie;
	}

	public ResponseCookie issue(Long memberId, String role) {
		Instant now = clock.instant();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(String.valueOf(memberId))
				.claim("role", role)
				.issuedAt(now)
				.expiresAt(now.plus(TTL))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build(); // 빼면 기본값 RS256으로 서명하려다 실패한다
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

		return ResponseCookie.from(COOKIE_NAME, token)
				.httpOnly(true)
				.secure(secureCookie)
				.sameSite("Lax")
				.path("/")
				.maxAge(TTL)
				.build();
	}
}
