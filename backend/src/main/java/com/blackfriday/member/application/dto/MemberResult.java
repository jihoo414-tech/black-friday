package com.blackfriday.member.application.dto;

import com.blackfriday.member.domain.Member;
import com.blackfriday.member.domain.Role;

/** 서비스 밖으로 내보내는 회원 정보. 비밀번호 해시는 담지 않는다. */
public record MemberResult(Long id, String email, Role role) {

	public static MemberResult from(Member member) {
		return new MemberResult(member.getId(), member.getEmail(), member.getRole());
	}
}
