package com.blackfriday.global.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.web.util.WebUtils;
import jakarta.servlet.http.Cookie;

/** 접근 토큰 서명 키. 발급과 검증이 같은 키를 쓴다 (ADR-011). */
@Configuration
class JwtConfig {

	@Bean
	SecretKey jwtSecretKey(@Value("${blackfriday.jwt.secret}") String secret) {
		return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}

	@Bean
	JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
		return NimbusJwtEncoder.withSecretKey(jwtSecretKey).build();
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey jwtSecretKey, Clock clock) {
		JwtTimestampValidator timestampValidator = new JwtTimestampValidator();
		timestampValidator.setClock(clock); // 만료는 시스템 시각이 아니라 앱 시각으로 판단한다. 테스트에서 시각을 바꿀 수 있게 하기 위해서다
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey).build();
		decoder.setJwtValidator(timestampValidator);
		return decoder;
	}

	/** 토큰을 Authorization 헤더가 아니라 httpOnly 쿠키에서 읽는다. */
	@Bean
	BearerTokenResolver bearerTokenResolver() {
		return request -> {
			if (SecurityConfig.PUBLIC_REQUESTS.matches(request)) {
				return null;
			}
			Cookie cookie = WebUtils.getCookie(request, AccessTokenIssuer.COOKIE_NAME);
			return cookie == null ? null : cookie.getValue();
		};
	}

	/** 토큰의 role 클레임(CUSTOMER, OPERATOR)을 hasRole()이 보는 ROLE_ 권한으로 바꾼다. 기본값은 scope 클레임을 본다. */
	@Bean
	JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
		authoritiesConverter.setAuthoritiesClaimName("role");
		authoritiesConverter.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
		return converter;
	}
}
