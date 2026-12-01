package com.blackfriday.member.presentation;

import com.blackfriday.global.web.ApiResponse;
import com.blackfriday.member.application.MemberService;
import com.blackfriday.member.domain.Member;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
		Member member = memberService.signup(request.email(), request.password());
		return ApiResponse.ok(new SignupResponse(member.getId(), member.getEmail()));
	}

	record SignupRequest(@NotBlank @Email String email, @NotNull @Size(min = 8) @MaxBytes(72) String password) {
	}

	record SignupResponse(Long id, String email) {
	}
}
