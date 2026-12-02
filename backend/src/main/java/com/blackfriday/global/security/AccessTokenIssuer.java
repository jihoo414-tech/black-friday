package com.blackfriday.global.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** 접근 토큰(JWT, 30분)을 만든다 (ADR-011). 쿠키에 싣는 일은 AccessTokenCookie가 한다. */
@Component
public class AccessTokenIssuer {

	static final Duration TTL = Duration.ofMinutes(30);

	private final JwtEncoder jwtEncoder;
	private final Clock clock;

	AccessTokenIssuer(JwtEncoder jwtEncoder, Clock clock) {
		this.jwtEncoder = jwtEncoder;
		this.clock = clock;
	}

	public String issue(Long memberId, String role) {
		Instant now = clock.instant();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(String.valueOf(memberId))
				.claim("role", role)
				.issuedAt(now)
				.expiresAt(now.plus(TTL))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build(); // 빼면 기본값 RS256으로 서명하려다 실패한다
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
