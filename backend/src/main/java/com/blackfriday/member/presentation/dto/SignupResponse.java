package com.blackfriday.member.presentation.dto;

import com.blackfriday.member.application.dto.MemberResult;

public record SignupResponse(Long id, String email) {

	public static SignupResponse from(MemberResult result) {
		return new SignupResponse(result.id(), result.email());
	}
}
