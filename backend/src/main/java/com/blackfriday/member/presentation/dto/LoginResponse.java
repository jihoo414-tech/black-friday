package com.blackfriday.member.presentation.dto;

import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.domain.Role;

public record LoginResponse(Long id, String email, Role role) {

	public static LoginResponse from(MemberResult result) {
		return new LoginResponse(result.id(), result.email(), result.role());
	}
}
