package com.blackfriday.global.security;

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
		return ResponseCookie.from(NAME, token)
				.httpOnly(true)
				.secure(secure)
				.sameSite("Lax")
				.path("/")
				.maxAge(AccessTokenIssuer.TTL)
				.build();
	}
}
