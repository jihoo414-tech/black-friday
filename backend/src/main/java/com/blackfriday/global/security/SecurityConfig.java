package com.blackfriday.global.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

/** 요청 입구의 역할 검사 (ADR-011). "자기 데이터만" 검사는 각 모듈이 한다. */
@Configuration
class SecurityConfig {

	/** 로그인 없이 열리는 요청. 여기서는 접근 토큰 쿠키를 읽지 않는다(JwtConfig). 만료된 쿠키가 남아 있어도 막히지 않게 하기 위해서다. */
	static final RequestMatcher PUBLIC_REQUESTS = new OrRequestMatcher(
			// /error: 공개 API의 500이 401로 가려지지 않게. /actuator/health: Compose 헬스체크
			pathPattern("/error"),
			pathPattern("/actuator/health"),
			pathPattern("/api/server-time"),
			pathPattern("/api/test/**"),
			pathPattern(HttpMethod.POST, "/api/auth/signup"),
			pathPattern(HttpMethod.POST, "/api/auth/login"),
			pathPattern(HttpMethod.POST, "/api/auth/refresh"),
			pathPattern(HttpMethod.POST, "/api/auth/logout"),
			// 비회원도 상품 목록·상세와 정가를 본다 (티켓 03)
			pathPattern(HttpMethod.GET, "/api/products"),
			pathPattern(HttpMethod.GET, "/api/products/{id}"));

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) throws Exception {
		// 필터에서 난 401/403도 GlobalExceptionHandler가 같은 응답 형식으로 쓴다 (ADR-015)
		AuthenticationEntryPoint entryPoint = (request, response, ex) -> resolver.resolveException(request, response, null, ex);
		return http
				.csrf(AbstractHttpConfigurer::disable) // SameSite=Lax 쿠키로 막는다 (ADR-014)

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)

				.oauth2ResourceServer(resourceServer -> resourceServer
						.jwt(Customizer.withDefaults())
						.authenticationEntryPoint(entryPoint)) // 만료, 위조 토큰. 기본값은 본문 없이 401만 쓴다

				.authorizeHttpRequests(auth -> auth
						.requestMatchers(PUBLIC_REQUESTS).permitAll()
						.requestMatchers("/api/operator/**").hasRole("OPERATOR")
						.anyRequest().authenticated())

				.exceptionHandling(e -> e
						.authenticationEntryPoint(entryPoint)
						.accessDeniedHandler((request, response, ex) -> resolver.resolveException(request, response, null, ex)))
				.build();
	}
}
