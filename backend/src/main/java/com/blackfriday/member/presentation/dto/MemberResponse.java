package com.blackfriday.member.presentation.dto;

import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.domain.Role;

/** 로그인과 내 정보 조회가 함께 쓰는 회원 응답. 가입 응답은 역할을 싣지 않아 따로 둔다. */
public record MemberResponse(Long id, String email, Role role) {

	public static MemberResponse from(MemberResult result) {
		return new MemberResponse(result.id(), result.email(), result.role());
	}
}
