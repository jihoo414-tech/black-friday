package com.blackfriday.member.presentation;

import com.blackfriday.global.security.AccessTokenCookie;
import com.blackfriday.global.security.RefreshTokenCookie;
import com.blackfriday.global.web.ApiResponse;
import com.blackfriday.member.application.MemberService;
import com.blackfriday.member.application.RefreshTokenService;
import com.blackfriday.member.application.dto.LoginResult;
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
	private final AccessTokenCookie accessTokenCookie;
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
		LoginResult result = memberService.login(request.email(), request.password());
		ResponseCookie accessCookie = accessTokenCookie.create(result.accessToken());
		ResponseCookie refreshCookie = refreshTokenCookie.create(result.refreshToken(), RefreshToken.TTL);
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, accessCookie.toString(), refreshCookie.toString())
				.body(ApiResponse.ok(LoginResponse.from(result.member())));
	}

	@PostMapping("/refresh")
	ResponseEntity<ApiResponse<Void>> refresh(
			@CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
		String accessToken = refreshTokenService.reissueAccessToken(refreshToken);
		ResponseCookie accessCookie = accessTokenCookie.create(accessToken);
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, accessCookie.toString())
				.body(ApiResponse.ok(null));
	}

	@PostMapping("/logout")
	ResponseEntity<ApiResponse<Void>> logout(
			@CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
		refreshTokenService.revoke(refreshToken);
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, accessTokenCookie.delete().toString(), refreshTokenCookie.delete().toString())
				.body(ApiResponse.ok(null));
	}

	@GetMapping("/me")
	ApiResponse<MeResponse> me(@AuthenticationPrincipal Jwt jwt) {
		Long memberId = Long.valueOf(jwt.getSubject());
		MemberResult result = memberService.getMember(memberId);
		return ApiResponse.ok(MeResponse.from(result));
	}
}
