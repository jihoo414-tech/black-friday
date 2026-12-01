package com.blackfriday.member.presentation;

import com.blackfriday.global.web.ApiResponse;
import com.blackfriday.member.application.MemberService;
import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.presentation.dto.LoginRequest;
import com.blackfriday.member.presentation.dto.LoginResponse;
import com.blackfriday.member.presentation.dto.SignupRequest;
import com.blackfriday.member.presentation.dto.SignupResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
		MemberResult result = memberService.signup(request.email(), request.password());
		return ApiResponse.ok(SignupResponse.from(result));
	}

	@PostMapping("/login")
	ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
		MemberResult result = memberService.login(request.email(), request.password());
		return ApiResponse.ok(LoginResponse.from(result));
	}
}
