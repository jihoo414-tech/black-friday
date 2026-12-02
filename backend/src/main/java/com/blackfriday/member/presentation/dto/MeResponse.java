package com.blackfriday.member.presentation.dto;

import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.domain.Role;

public record MeResponse(Long id, String email, Role role) {

	public static MeResponse from(MemberResult result) {
		return new MeResponse(result.id(), result.email(), result.role());
	}
}
