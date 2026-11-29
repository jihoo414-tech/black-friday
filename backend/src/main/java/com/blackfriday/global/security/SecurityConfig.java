package com.blackfriday.global.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/** 요청 입구의 역할 검사 (ADR-011). "자기 데이터만" 검사는 각 모듈이 한다. */
@Configuration
class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.csrf(AbstractHttpConfigurer::disable) // SameSite=Lax 쿠키로 막는다 (ADR-014)

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)

				.authorizeHttpRequests(auth -> auth
						// /error: 공개 API의 500이 401로 가려지지 않게. /actuator/health: Compose 헬스체크
						.requestMatchers("/error", "/actuator/health", "/api/server-time", "/api/test/**").permitAll()
						.requestMatchers(HttpMethod.POST,
								"/api/auth/signup", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
						.requestMatchers("/api/operator/**").hasRole("OPERATOR")
						.anyRequest().authenticated())

				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.build();
	}
}
