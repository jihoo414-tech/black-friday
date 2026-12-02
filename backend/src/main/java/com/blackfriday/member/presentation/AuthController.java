package com.blackfriday.member.presentation;

import com.blackfriday.global.security.AccessTokenIssuer;
import com.blackfriday.global.security.RefreshTokenCookie;
import com.blackfriday.global.web.ApiResponse;
import com.blackfriday.member.application.MemberService;
import com.blackfriday.member.application.RefreshTokenService;
import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.domain.RefreshToken;
import com.blackfriday.member.presentation.dto.LoginRequest;
import com.blackfriday.member.presentation.dto.LoginResponse;
import com.blackfriday.member.presentation.dto.MeResponse;
import com.blackfriday.member.presentation.dto.SignupRequest;
import com.blackfriday.member.presentation.dto.SignupResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

	private final MemberService memberService;
	private final AccessTokenIssuer accessTokenIssuer;
	private final RefreshTokenService refreshTokenService;
	private final RefreshTokenCookie refreshTokenCookie;

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
		MemberResult result = memberService.signup(request.email(), request.password());
		return ApiResponse.ok(SignupResponse.from(result));
	}

	@PostMapping("/login")
	ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
		MemberResult result = memberService.login(request.email(), request.password());
		ResponseCookie accessCookie = accessTokenIssuer.issue(result.id(), result.role().name());
		String refreshToken = refreshTokenService.issue(result.id());
		ResponseCookie refreshCookie = refreshTokenCookie.create(refreshToken, RefreshToken.TTL);
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, accessCookie.toString(), refreshCookie.toString())
				.body(ApiResponse.ok(LoginResponse.from(result)));
	}

	@PostMapping("/refresh")
	ResponseEntity<ApiResponse<Void>> refresh(
			@CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
		MemberResult result = refreshTokenService.refresh(refreshToken);
		ResponseCookie accessCookie = accessTokenIssuer.issue(result.id(), result.role().name());
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, accessCookie.toString())
				.body(ApiResponse.ok(null));
	}

	@GetMapping("/me")
	ApiResponse<MeResponse> me(@AuthenticationPrincipal Jwt jwt) {
		Long memberId = Long.valueOf(jwt.getSubject());
		MemberResult result = memberService.getMember(memberId);
		return ApiResponse.ok(MeResponse.from(result));
	}
}
