package com.blackfriday.global.security;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** 접근 토큰 쿠키 (ADR-011, ADR-014). 모든 요청에 실리도록 경로는 /다. */
@Component
public class AccessTokenCookie {

	public static final String NAME = "access_token";

	private final boolean secure;

	AccessTokenCookie(@Value("${blackfriday.cookie.secure}") boolean secure) {
		this.secure = secure;
	}

	public ResponseCookie create(String token) {
		return cookie(token, AccessTokenIssuer.TTL);
	}

	/** 브라우저가 쿠키를 지우게 한다. 이름, 경로가 같아야 같은 쿠키로 본다. */
	public ResponseCookie delete() {
		return cookie("", Duration.ZERO);
	}

	private ResponseCookie cookie(String value, Duration maxAge) {
		return ResponseCookie.from(NAME, value)
				.httpOnly(true)
				.secure(secure)
				.sameSite("Lax")
				.path("/")
				.maxAge(maxAge)
				.build();
	}
}
