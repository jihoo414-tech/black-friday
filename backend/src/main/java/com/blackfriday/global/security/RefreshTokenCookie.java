package com.blackfriday.global.security;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** 재발급 토큰 쿠키 (ADR-011). 재발급, 로그아웃 요청에만 실리도록 경로를 /api/auth로 좁힌다. */
@Component
public class RefreshTokenCookie {

	public static final String NAME = "refresh_token";

	private final boolean secure;

	RefreshTokenCookie(@Value("${blackfriday.cookie.secure}") boolean secure) {
		this.secure = secure;
	}

	/** 브라우저가 쿠키를 지우게 한다. 이름, 경로가 같아야 같은 쿠키로 본다. */
	public ResponseCookie delete() {
		return create("", Duration.ZERO);
	}

	public ResponseCookie create(String token, Duration maxAge) {
		return ResponseCookie.from(NAME, token)
				.httpOnly(true)
				.secure(secure)
				.sameSite("Lax")
				.path("/api/auth")
				.maxAge(maxAge)
				.build();
	}
}
